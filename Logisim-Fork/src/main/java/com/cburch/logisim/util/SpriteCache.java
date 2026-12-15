/* Pre-rendered small drawings (gate bodies, wires, pins). Part of the BadVision performance work. */

package com.cburch.logisim.util;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.cburch.logisim.prefs.BadVisionTheme;

/**
 * Cache of rendered small drawings: gate bodies (fill + outline), wire segments, pins and
 * negation bubbles.
 *
 * <p>Rasterizing an anti-aliased curved shape is by far the most expensive thing a
 * gate does on repaint, and the body of a gate never changes with the signal
 * values (only the input lines and pins do). So the body is rendered once into a
 * small premultiplied-ARGB image and copied onto the canvas on later repaints.
 *
 * <p>The copy is pixel-exact: the image is rendered with the very same transform
 * (zoom, rotation) and the same fractional sub-pixel offset the direct drawing
 * would have used, and Java2D rasterization is invariant to whole-pixel shifts.
 * Anything unusual (non-default composite or paint, huge images) falls back to
 * the original direct drawing, so the worst case is the old behaviour.
 *
 * <p>Disable with {@code -Dlogisim.gateSprites=false} to compare with direct drawing.
 */
public final class SpriteCache {
	/** Draws the body at the origin of the given graphics' coordinate system. */
	public interface Body {
		void paint(Graphics2D g);
	}

	static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("logisim.gateSprites"));

	private static final int MAX_SIDE = 480; // px; larger sprites are drawn directly
	private static final long MAX_BYTES = 16L * 1024 * 1024;
	private static final int WINDOW = 4096;
	private static final int BYPASS_CALLS = 20000;
	private static int hits, misses, bypass; // only a heuristic; races between threads are harmless

	private static final class Key {
		final int kind, a, b, c, epoch, color, aa, strokeCtl, stroke;
		final boolean themed;
		final long m00, m10, m01, m11, fx, fy;
		final int hash;

		Key(int kind, int a, int b, int c, int stroke, int epoch, boolean themed, int color, int aa, int strokeCtl,
				double m00, double m10, double m01, double m11, double fx, double fy) {
			this.kind = kind; this.a = a; this.b = b; this.c = c; this.stroke = stroke; this.epoch = epoch;
			this.themed = themed; this.color = color; this.aa = aa; this.strokeCtl = strokeCtl;
			this.m00 = Double.doubleToLongBits(m00); this.m10 = Double.doubleToLongBits(m10);
			this.m01 = Double.doubleToLongBits(m01); this.m11 = Double.doubleToLongBits(m11);
			this.fx = Double.doubleToLongBits(fx); this.fy = Double.doubleToLongBits(fy);
			int h = kind;
			h = h * 31 + a; h = h * 31 + b; h = h * 31 + c; h = h * 31 + epoch; h = h * 31 + color;
			h = h * 31 + aa; h = h * 31 + strokeCtl + (themed ? 1 : 0); h = h * 31 + stroke;
			h = h * 31 + Long.hashCode(this.m00); h = h * 31 + Long.hashCode(this.m10);
			h = h * 31 + Long.hashCode(this.m01); h = h * 31 + Long.hashCode(this.m11);
			h = h * 31 + Long.hashCode(this.fx); h = h * 31 + Long.hashCode(this.fy);
			this.hash = h;
		}

		@Override
		public int hashCode() { return hash; }

		@Override
		public boolean equals(Object o) {
			if (!(o instanceof Key)) return false;
			Key k = (Key) o;
			return hash == k.hash && kind == k.kind && a == k.a && b == k.b && c == k.c && stroke == k.stroke && epoch == k.epoch
					&& themed == k.themed && color == k.color && aa == k.aa && strokeCtl == k.strokeCtl
					&& m00 == k.m00 && m10 == k.m10 && m01 == k.m01 && m11 == k.m11 && fx == k.fx && fy == k.fy;
		}
	}

	private static final class Sprite {
		final BufferedImage image;
		final int dx, dy; // offset of the image from the (whole-pixel) device origin of the gate
		Sprite(BufferedImage image, int dx, int dy) { this.image = image; this.dx = dx; this.dy = dy; }
		long bytes() { return 4L * image.getWidth() * image.getHeight(); }
	}

	private static final Map<Key, Sprite> CACHE = new LinkedHashMap<Key, Sprite>(256, 0.75f, true);
	private static long cacheBytes = 0;

	private static final AffineTransform IDENTITY = new AffineTransform();

	private SpriteCache() { }

	private static int hintId(Object v) { return v == null ? -1 : System.identityHashCode(v); }

	/**
	 * Draws a body through the cache. The body is drawn with its origin at (ox, oy) of the given
	 * graphics' coordinate system; (lx, ly, lw, lh) is a rectangle in the body's own coordinates
	 * that contains everything it draws, strokes and anti-aliasing included. When
	 * {@code strokeMatters} is true the graphics' current stroke is part of the cache key and is
	 * used for rendering (otherwise the body must set its own stroke).
	 *
	 * @return true if the body was drawn; false if the caller must draw it directly.
	 */
	public static boolean paint(Graphics g, int kind, int a, int b, int c, boolean strokeMatters, int ox, int oy,
			int lx, int ly, int lw, int lh, Body body) {
		if (!ENABLED || !(g instanceof Graphics2D)) return false;
		Graphics2D g2 = (Graphics2D) g;
		if (bypass > 0) { bypass--; return false; }
		// Only raster targets (screen, images). Printers and vector exports must keep real shapes.
		java.awt.GraphicsConfiguration gc = g2.getDeviceConfiguration();
		if (gc == null) return false;
		int devType = gc.getDevice().getType();
		if (devType != java.awt.GraphicsDevice.TYPE_RASTER_SCREEN && devType != java.awt.GraphicsDevice.TYPE_IMAGE_BUFFER) return false;
		if (!(g2.getPaint() instanceof Color)) return false;
		java.awt.Composite comp = g2.getComposite();
		if (!(comp instanceof AlphaComposite)) return false;
		AlphaComposite ac = (AlphaComposite) comp;
		if (ac.getRule() != AlphaComposite.SRC_OVER || ac.getAlpha() != 1.0f) return false;

		int strokeId = 0;
		java.awt.Stroke stroke = null;
		if (strokeMatters) {
			stroke = g2.getStroke();
			if (!(stroke instanceof java.awt.BasicStroke)) return false;
			java.awt.BasicStroke bs = (java.awt.BasicStroke) stroke;
			if (bs.getDashArray() != null) return false;
			strokeId = Float.floatToIntBits(bs.getLineWidth());
			strokeId = strokeId * 31 + bs.getEndCap();
			strokeId = strokeId * 31 + bs.getLineJoin();
			strokeId = strokeId * 31 + Float.floatToIntBits(bs.getMiterLimit());
		}

		AffineTransform t = g2.getTransform();
		double m00 = t.getScaleX(), m10 = t.getShearY(), m01 = t.getShearX(), m11 = t.getScaleY();
		// device position of the body origin
		double tx = t.getTranslateX() + m00 * ox + m01 * oy;
		double ty = t.getTranslateY() + m10 * ox + m11 * oy;
		if (Double.isNaN(tx + ty + m00 + m10 + m01 + m11) || Math.abs(tx) > 1e8 || Math.abs(ty) > 1e8) return false;
		double ix = Math.floor(tx), iy = Math.floor(ty);
		double fx = tx - ix, fy = ty - iy;

		Color color = (Color) g2.getPaint();
		Object aaHint = g2.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		// Without anti-aliasing drawing is cheap and not shift-invariant for odd shapes: draw directly.
		if (aaHint != RenderingHints.VALUE_ANTIALIAS_ON) return false;
		Object scHint = g2.getRenderingHint(RenderingHints.KEY_STROKE_CONTROL);
		Key key = new Key(kind, a, b, c, strokeId, BadVisionTheme.epoch(), BadVisionTheme.isActive(), color.getRGB(),
				hintId(aaHint), hintId(scHint), m00, m10, m01, m11, fx, fy);

		Sprite sp;
		synchronized (CACHE) {
			sp = CACHE.get(key);
		}
		if (sp != null) hits++; else misses++;
		if (hits + misses >= WINDOW) {
			// If the working set does not fit in the cache (hit rate under 50%), rendering
			// sprites costs more than drawing directly: draw directly for a while.
			if (misses > hits) bypass = BYPASS_CALLS;
			hits = 0; misses = 0;
		}
		if (sp == null) {
			sp = render(g2, stroke, body, color, m00, m10, m01, m11, fx, fy, lx, ly, lw, lh);
			if (sp == null) return false;
			synchronized (CACHE) {
				Sprite old = CACHE.put(key, sp);
				if (old != null) cacheBytes -= old.bytes();
				cacheBytes += sp.bytes();
				if (cacheBytes > MAX_BYTES) {
					Iterator<Sprite> it = CACHE.values().iterator();
					while (cacheBytes > MAX_BYTES * 3 / 4 && it.hasNext()) {
						cacheBytes -= it.next().bytes();
						it.remove();
					}
				}
			}
		}
		g2.setTransform(IDENTITY);
		try {
			g2.drawImage(sp.image, (int) ix + sp.dx, (int) iy + sp.dy, null);
		} finally {
			g2.setTransform(t);
		}
		return true;
	}

	// ---- ready-made helpers; each one always draws, through the cache when it can ----

	/** Same as {@code g.drawLine(x1, y1, x2, y2)} with the graphics' current stroke and color. */
	public static void drawLine(Graphics g, final int x1, final int y1, final int x2, final int y2) {
		// A line and its reverse rasterize identically, so share one sprite.
		final boolean flip = x1 > x2 || (x1 == x2 && y1 > y2);
		final int ax = flip ? x2 : x1, ay = flip ? y2 : y1, dx = Math.abs(x2 - x1), dy = flip ? y1 - y2 : y2 - y1;
		if (g instanceof Graphics2D && ((Graphics2D) g).getStroke() instanceof java.awt.BasicStroke) {
			int pad = (int) Math.ceil(((java.awt.BasicStroke) ((Graphics2D) g).getStroke()).getLineWidth()) + 3;
			int lx = -pad, ly = Math.min(0, dy) - pad, lw = dx + 2 * pad, lh = Math.abs(dy) + 2 * pad;
			if (paint(g, 10, dx, dy, 0, true, ax, ay, lx, ly, lw, lh, new Body() {
				public void paint(Graphics2D ig) { ig.drawLine(0, 0, dx, dy); }
			})) return;
		}
		g.drawLine(x1, y1, x2, y2);
	}

	/** Same as {@code g.fillOval(x, y, w, h)}. */
	public static void fillOval(Graphics g, int x, int y, final int w, final int h) {
		if (paint(g, 11, w, h, 0, false, x, y, -3, -3, w + 6, h + 6, new Body() {
			public void paint(Graphics2D ig) { ig.fillOval(0, 0, w, h); }
		})) return;
		g.fillOval(x, y, w, h);
	}

	/** Same as {@code g.drawOval(x, y, w, h)} after {@code switchToWidth(g, 2)}: the negation bubble. */
	public static void drawBubble(Graphics g, int x, int y, final int w, final int h) {
		GraphicsUtil.switchToWidth(g, 2);
		if (paint(g, 12, w, h, 0, true, x, y, -4, -4, w + 8, h + 8, new Body() {
			public void paint(Graphics2D ig) { ig.drawOval(0, 0, w, h); }
		})) return;
		g.drawOval(x, y, w, h);
	}

	private static Sprite render(Graphics2D dest, java.awt.Stroke stroke, Body body, Color color, double m00, double m10,
			double m01, double m11, double fx, double fy, int lx, int ly, int lw, int lh) {
		// device-space bounding box of the local rectangle (relative to the whole-pixel origin)
		double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
		for (int i = 0; i < 4; i++) {
			double x = lx + ((i & 1) != 0 ? lw : 0), y = ly + ((i & 2) != 0 ? lh : 0);
			double dx = m00 * x + m01 * y + fx, dy = m10 * x + m11 * y + fy;
			minX = Math.min(minX, dx); maxX = Math.max(maxX, dx);
			minY = Math.min(minY, dy); maxY = Math.max(maxY, dy);
		}
		int x0 = (int) Math.floor(minX) - 2, y0 = (int) Math.floor(minY) - 2;
		int w = (int) Math.ceil(maxX) + 2 - x0, h = (int) Math.ceil(maxY) + 2 - y0;
		if (w <= 0 || h <= 0 || w > MAX_SIDE || h > MAX_SIDE) return null;

		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
		Graphics2D ig = img.createGraphics();
		try {
			ig.setRenderingHints(dest.getRenderingHints());
			ig.setTransform(new AffineTransform(m00, m10, m01, m11, fx - x0, fy - y0));
			ig.setColor(color);
			if (stroke != null) ig.setStroke(stroke);
			body.paint(ig);
		} finally {
			ig.dispose();
		}
		return new Sprite(img, x0, y0);
	}
}
