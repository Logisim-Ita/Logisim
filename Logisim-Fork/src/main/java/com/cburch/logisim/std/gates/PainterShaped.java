/* Copyright (c) 2010, Carl Burch. License information is located in the
 * com.cburch.logisim.Main source code and at www.cburch.com/logisim/. */

package com.cburch.logisim.std.gates;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.GeneralPath;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.HashMap;

import com.cburch.logisim.data.Direction;
import com.cburch.logisim.data.Location;
import com.cburch.logisim.data.Value;
import com.cburch.logisim.instance.InstancePainter;
import com.cburch.logisim.prefs.BadVisionTheme;
import com.cburch.logisim.util.GraphicsUtil;
import com.cburch.logisim.util.SpriteCache;

public class PainterShaped {
	private static final GeneralPath PATH_NARROW;
	private static final GeneralPath PATH_MEDIUM;
	private static final GeneralPath PATH_WIDE;

	private static final GeneralPath SHIELD_NARROW;
	private static final GeneralPath SHIELD_MEDIUM;
	private static final GeneralPath SHIELD_WIDE;

	static {
		PATH_NARROW = new GeneralPath();
		PATH_NARROW.moveTo(0, 0);
		PATH_NARROW.quadTo(-10, -15, -30, -15);
		PATH_NARROW.quadTo(-22, 0, -30, 15);
		PATH_NARROW.quadTo(-10, 15, 0, 0);
		PATH_NARROW.closePath();

		PATH_MEDIUM = new GeneralPath();
		PATH_MEDIUM.moveTo(0, 0);
		PATH_MEDIUM.quadTo(-20, -25, -50, -25);
		PATH_MEDIUM.quadTo(-37, 0, -50, 25);
		PATH_MEDIUM.quadTo(-20, 25, 0, 0);
		PATH_MEDIUM.closePath();

		PATH_WIDE = new GeneralPath();
		PATH_WIDE.moveTo(0, 0);
		PATH_WIDE.quadTo(-25, -35, -70, -35);
		PATH_WIDE.quadTo(-50, 0, -70, 35);
		PATH_WIDE.quadTo(-25, 35, 0, 0);
		PATH_WIDE.closePath();

		SHIELD_NARROW = new GeneralPath();
		SHIELD_NARROW.moveTo(-30, -15);
		SHIELD_NARROW.quadTo(-22, 0, -30, 15);

		SHIELD_MEDIUM = new GeneralPath();
		SHIELD_MEDIUM.moveTo(-50, -25);
		SHIELD_MEDIUM.quadTo(-37, 0, -50, 25);

		SHIELD_WIDE = new GeneralPath();
		SHIELD_WIDE.moveTo(-70, -35);
		SHIELD_WIDE.quadTo(-50, 0, -70, 35);
	}

	private static HashMap<Integer, int[]> INPUT_LENGTHS = new HashMap<Integer, int[]>();

	private static GeneralPath computeShield(int width, int height) {
		GeneralPath base;
		if (width < 40) {
			base = SHIELD_NARROW;
		} else if (width < 60) {
			base = SHIELD_MEDIUM;
		} else {
			base = SHIELD_WIDE;
		}

		if (height <= width) { // no wings
			return base;
		} else { // we need to add wings
			int wingHeight = (height - width) / 2;
			int dx = Math.min(20, wingHeight / 4);

			GeneralPath path = new GeneralPath();
			path.moveTo(-width, -height / 2);
			path.quadTo(-width + dx, -(width + height) / 4, -width, -width / 2);
			path.append(base, true);
			path.quadTo(-width + dx, (width + height) / 4, -width, height / 2);
			return path;
		}
	}

	private static int[] getInputLineLengths(GateAttributes attrs, AbstractGate factory) {
		int inputs = attrs.inputs;
		int mainHeight = ((Integer) attrs.size.getValue()).intValue();
		Integer key = Integer.valueOf(inputs * 31 + mainHeight);
		Object ret = INPUT_LENGTHS.get(key);
		if (ret != null) {
			return (int[]) ret;
		}

		Direction facing = attrs.facing;
		if (facing != Direction.EAST) {
			attrs = (GateAttributes) attrs.clone();
			attrs.facing = Direction.EAST;
		}

		int[] lengths = new int[inputs];
		INPUT_LENGTHS.put(key, lengths);
		int width = mainHeight;
		Location loc0 = OrGate.FACTORY.getInputOffset(attrs, 0);
		Location locn = OrGate.FACTORY.getInputOffset(attrs, inputs - 1);
		int totalHeight = 10 + loc0.manhattanDistanceTo(locn);
		if (totalHeight < width)
			totalHeight = width;

		GeneralPath path = computeShield(width, totalHeight);
		for (int i = 0; i < inputs; i++) {
			Location loci = OrGate.FACTORY.getInputOffset(attrs, i);
			Point2D p = new Point2D.Float(loci.getX() + 1, loci.getY());
			int iters = 0;
			while (path.contains(p) && iters < 15) {
				iters++;
				p.setLocation(p.getX() + 1, p.getY());
			}
			if (iters >= 15)
				iters = 0;
			lengths[i] = iters;
		}

		/*
		 * used prior to 2.5.1, when moved to GeneralPath int wingHeight = (totalHeight
		 * - mainHeight) / 2; double wingCenterX = wingHeight * Math.sqrt(3) / 2; double
		 * mainCenterX = mainHeight * Math.sqrt(3) / 2;
		 * 
		 * for (int i = 0; i < inputs; i++) { Location loci =
		 * factory.getInputOffset(attrs, i); int disti = 5 +
		 * loc0.manhattanDistanceTo(loci); if (disti > totalHeight - disti) { // ensure
		 * on top half disti = totalHeight - disti; } double dx; if (disti < wingHeight)
		 * { // point is on wing int dy = wingHeight / 2 - disti; dx =
		 * Math.sqrt(wingHeight * wingHeight - dy * dy) - wingCenterX; } else { // point
		 * is on main shield int dy = totalHeight / 2 - disti; dx = Math.sqrt(mainHeight
		 * * mainHeight - dy * dy) - mainCenterX; } lengths[i] = (int) (dx - 0.5); }
		 */
		return lengths;
	}

	// The AND body only depends on the gate width, so build each shape once
	// instead of allocating a GeneralPath + Arc2D for every gate on every repaint.
	private static final java.util.concurrent.ConcurrentHashMap<Integer, GeneralPath> AND_BODIES =
			new java.util.concurrent.ConcurrentHashMap<Integer, GeneralPath>();

	private static GeneralPath getAndBody(int width) {
		Integer key = Integer.valueOf(width);
		GeneralPath body = AND_BODIES.get(key);
		if (body == null) {
			body = new GeneralPath();
			double left = -width + 1;
			double half = width / 2.0;
			body.moveTo(-half, -half);
			body.lineTo(left, -half);
			body.lineTo(left, half);
			body.lineTo(-half, half);
			body.append(new Arc2D.Double(-width, -half, width, width, -90, 180, Arc2D.OPEN), true);
			body.closePath();
			AND_BODIES.put(key, body);
		}
		return body;
	}

	private static final GeneralPath NOT_TRIANGLE_NARROW = makeNotTriangle(-6, -19, 6);
	private static final GeneralPath NOT_TRIANGLE_WIDE = makeNotTriangle(-10, -29, 7);

	private static GeneralPath makeNotTriangle(int tipX, int baseX, int halfHeight) {
		GeneralPath triangle = new GeneralPath();
		triangle.moveTo(tipX, 0);
		triangle.lineTo(baseX, -halfHeight);
		triangle.lineTo(baseX, halfHeight);
		triangle.closePath();
		return triangle;
	}

	static void paintAnd(InstancePainter painter, final int width, final int height) {
		Graphics g = painter.getGraphics();
		int ext = Math.max(width, height) / 2 + 6;
		if (SpriteCache.paint(g, 1, width, height, 0, false, 0, 0, -width - 6, -ext, width + 12, 2 * ext,
				new SpriteCache.Body() {
					public void paint(Graphics2D ig) { paintAndBody(ig, width, height); }
				})) {
			GraphicsUtil.switchToWidth(g, 2); // same final state as the direct drawing
			return;
		}
		paintAndBody(g, width, height);
	}

	private static void paintAndBody(Graphics g, int width, int height) {
		Color oldColor = g.getColor();
		Graphics2D g2 = (Graphics2D) g;

		if (BadVisionTheme.isActive()) {
			// The shape follows the official Logisim-ITA coordinates exactly:
			// same left edge, same circular arc center/radius and same width.
			// Only the central D body is filled; extra input-height is still
			// represented by the original vertical extension below.
			g.setColor(BadVisionTheme.GATE_FILL);
			g2.fill(getAndBody(width));
		}

		// Official Logisim-ITA outline: do not change these dimensions.
		GraphicsUtil.switchToWidth(g, 2);
		int[] xp = new int[] { -width / 2, -width + 1, -width + 1, -width / 2 };
		int[] yp = new int[] { -width / 2, -width / 2, width / 2, width / 2 };
		g.setColor(BadVisionTheme.isActive() ? BadVisionTheme.OUTLINE_DEEP : oldColor);
		GraphicsUtil.drawCenteredArc(g, -width / 2, 0, width / 2, -90, 180);
		g.drawPolyline(xp, yp, 4);
		if (height > width) g.drawLine(-width + 1, -height / 2, -width + 1, height / 2);
		g.setColor(oldColor);
	}

	static void paintInputLines(InstancePainter painter, AbstractGate factory) {
		Location loc = painter.getLocation();
		boolean printView = painter.isPrintView();
		GateAttributes attrs = (GateAttributes) painter.getAttributeSet();
		Direction facing = attrs.facing;
		int inputs = attrs.inputs;
		int negated = attrs.negated;

		int[] lengths = getInputLineLengths(attrs, factory);
		if (painter.getInstance() == null) { // drawing ghost - negation bubbles
												// only
			for (int i = 0; i < inputs; i++) {
				boolean iNegated = ((negated >> i) & 1) == 1;
				if (iNegated) {
					Location offs = factory.getInputOffset(attrs, i);
					Location loci = loc.translate(offs.getX(), offs.getY());
					Location cent = loci.translate(facing, lengths[i] + 5);
					painter.drawDongle(cent.getX(), cent.getY());
				}
			}
		} else {
			Graphics g = painter.getGraphics();
			Color baseColor = g.getColor();
			GraphicsUtil.switchToWidth(g, 3);
			for (int i = 0; i < inputs; i++) {
				Location offs = factory.getInputOffset(attrs, i);
				Location src = loc.translate(offs.getX(), offs.getY());
				int len = lengths[i];
				if (len != 0 && (!printView || painter.isPortConnected(i + 1))) {
					if (painter.getShowState()) {
						Value val = painter.getPort(i + 1);
						g.setColor(val.getColor());
					} else {
						g.setColor(baseColor);
					}
					Location dst = src.translate(facing, len);
					SpriteCache.drawLine(g, src.getX(), src.getY(), dst.getX(), dst.getY());
				}
				if (((negated >> i) & 1) == 1) {
					Location cent = src.translate(facing, lengths[i] + 5);
					g.setColor(baseColor);
					painter.drawDongle(cent.getX(), cent.getY());
					GraphicsUtil.switchToWidth(g, 3);
				}
			}
		}
	}

	static void paintNot(InstancePainter painter) {
		Graphics g = painter.getGraphics();
		final boolean narrow = painter.getAttributeValue(NotGate.ATTR_SIZE) == NotGate.SIZE_NARROW;
		if (SpriteCache.paint(g, 2, narrow ? 1 : 0, 0, 0, false, 0, 0, -36, -14, 46, 28,
				new SpriteCache.Body() {
					public void paint(Graphics2D ig) { paintNotBody(ig, narrow); }
				})) {
			GraphicsUtil.switchToWidth(g, 2);
			return;
		}
		paintNotBody(g, narrow);
	}

	private static void paintNotBody(Graphics g, boolean narrow) {
		Color oldColor = g.getColor();
		Graphics2D g2 = (Graphics2D) g;
		int tipX = narrow ? -6 : -10;
		int baseX = narrow ? -19 : -29;
		int halfHeight = narrow ? 6 : 7;
		int bubble = narrow ? 6 : 9;

		if (BadVisionTheme.isActive()) {
			GeneralPath triangle = narrow ? NOT_TRIANGLE_NARROW : NOT_TRIANGLE_WIDE;
			g.setColor(BadVisionTheme.GATE_FILL_ALT);
			g2.fill(triangle);
			g.setColor(BadVisionTheme.OUTLINE_DEEP);
			GraphicsUtil.switchToWidth(g, 2);
			g2.draw(triangle);
			g2.drawOval(tipX, -bubble / 2, bubble, bubble);
		} else if (narrow) {
			GraphicsUtil.switchToWidth(g, 2);
			int[] xp = new int[] { -6, -19, -19, -6 };
			int[] yp = new int[] { 0, -6, 6, 0 };
			g.drawPolyline(xp, yp, 4);
			g.drawOval(-6, -3, 6, 6);
		} else {
			GraphicsUtil.switchToWidth(g, 2);
			int[] xp = new int[] { -10, -29, -29, -10 };
			int[] yp = new int[] { 0, -7, 7, 0 };
			g.drawPolyline(xp, yp, 4);
			g.drawOval(-9, -4, 9, 9);
		}
		g.setColor(oldColor);
	}

	static void paintOr(InstancePainter painter, final int width, final int height) {
		Graphics g = painter.getGraphics();
		int ext = Math.max(width, height) / 2 + 6;
		if (SpriteCache.paint(g, 3, width, height, 0, false, 0, 0, -width - 6, -ext, width + 12, 2 * ext,
				new SpriteCache.Body() {
					public void paint(Graphics2D ig) { paintOrBody(ig, width, height); }
				})) {
			GraphicsUtil.switchToWidth(g, 2);
			return;
		}
		paintOrBody(g, width, height);
	}

	private static void paintOrBody(Graphics g, int width, int height) {
		Color oldColor = g.getColor();
		Graphics2D g2 = (Graphics2D) g;
		GraphicsUtil.switchToWidth(g, 2);

		GeneralPath path;
		if (width < 40) {
			path = PATH_NARROW;
		} else if (width < 60) {
			path = PATH_MEDIUM;
		} else {
			path = PATH_WIDE;
		}

		if (BadVisionTheme.isActive()) {
			g.setColor(BadVisionTheme.GATE_FILL_ALT);
			g2.fill(path);
			if (height > width) {
				GeneralPath extension = new GeneralPath(computeShield(width, height));
				extension.closePath();
				g2.fill(extension);
			}
			g.setColor(BadVisionTheme.OUTLINE_DEEP);
		}

		g2.draw(path);
		if (height > width) {
			paintShield(g, 0, width, height);
		}
		g.setColor(oldColor);
	}

	private static void paintShield(Graphics g, int xlate, int width, int height) {
		GraphicsUtil.switchToWidth(g, 2);
		g.translate(xlate, 0);
		((Graphics2D) g).draw(computeShield(width, height));
		g.translate(-xlate, 0);
	}

	static void paintXor(InstancePainter painter, final int width, final int height) {
		Graphics g = painter.getGraphics();
		int ext = Math.max(width, height) / 2 + 6;
		if (SpriteCache.paint(g, 4, width, height, 0, false, 0, 0, -width - 6, -ext, width + 12, 2 * ext,
				new SpriteCache.Body() {
					public void paint(Graphics2D ig) { paintXorBody(ig, width, height); }
				})) {
			GraphicsUtil.switchToWidth(g, 2);
			return;
		}
		paintXorBody(g, width, height);
	}

	private static void paintXorBody(Graphics g, int width, int height) {
		Color oldColor = g.getColor();
		paintOrBody(g, width - 10, width - 10);
		if (BadVisionTheme.isActive()) {
			GeneralPath extension = new GeneralPath(computeShield(width - 10, height));
			extension.closePath();
			AffineTransform offset = AffineTransform.getTranslateInstance(-10, 0);
			Shape shifted = offset.createTransformedShape(extension);
			g.setColor(BadVisionTheme.GATE_FILL_ALT);
			((Graphics2D) g).fill(shifted);
			g.setColor(BadVisionTheme.OUTLINE_DEEP);
		}
		paintShield(g, -10, width - 10, height);
		g.setColor(oldColor);
	}

	/** Draws a standard right-pointing buffer triangle using the original
	 * Logisim-ITA coordinates. The theme changes only its fill and outline. */
	static void paintBufferTriangle(InstancePainter painter, final int offset) {
		Graphics g = painter.getGraphics();
		if (SpriteCache.paint(g, 5, offset, 0, 0, false, 0, 0, offset - 26, -13, 34, 26,
				new SpriteCache.Body() {
					public void paint(Graphics2D ig) { paintBufferBody(ig, offset); }
				})) {
			GraphicsUtil.switchToWidth(g, 2);
			return;
		}
		paintBufferBody(g, offset);
	}

	private static void paintBufferBody(Graphics g, int offset) {
		Color oldColor = g.getColor();
		int[] xp = new int[] { offset, offset - 19, offset - 19, offset };
		int[] yp = new int[] { 0, -7, 7, 0 };
		if (BadVisionTheme.isActive()) {
			g.setColor(BadVisionTheme.GATE_FILL_BUFFER);
			g.fillPolygon(xp, yp, 3);
			g.setColor(BadVisionTheme.OUTLINE_DEEP);
			GraphicsUtil.switchToWidth(g, 2);
			g.drawPolyline(xp, yp, 4);
		} else {
			GraphicsUtil.switchToWidth(g, 2);
			g.drawPolyline(xp, yp, 4);
		}
		g.setColor(oldColor);
	}

	private PainterShaped() {
	}
}
