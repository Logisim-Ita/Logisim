/* Copyright (c) 2010, Carl Burch. License information is located in the
 * com.cburch.logisim.Main source code and at www.cburch.com/logisim/. */

package com.cburch.logisim.gui.main;

import java.awt.Rectangle;

import com.cburch.logisim.prefs.AppPreferences;

class CanvasPaintThread extends Thread {
	private static double REPAINT_TIMESPAN; // time to wait to get the selected framerate

	private static final double MIN_IDLE_FACTOR = 1.5; // idle time per ms spent painting

	private Canvas canvas;
	private Object lock;
	private boolean repaintRequested;
	private long nextRepaint;
	private boolean alive;
	private Rectangle repaintRectangle;

	public CanvasPaintThread(Canvas canvas) {
		this.canvas = canvas;
		lock = new Object();
		REPAINT_TIMESPAN = 1000 / Integer.parseInt(AppPreferences.REFRESH_RATE.get());
		repaintRequested = false;
		alive = true;
		nextRepaint = System.currentTimeMillis();
	}

	public void requentRepaint(Rectangle rect) {
		synchronized (lock) {
			if (repaintRequested) {
				if (repaintRectangle != null) {
					repaintRectangle.add(rect);
				}
			} else {
				repaintRequested = true;
				repaintRectangle = rect;
				lock.notifyAll();
			}
		}
	}

	public void requestRepaint() {
		synchronized (lock) {
			if (!repaintRequested) {
				repaintRequested = true;
				repaintRectangle = null;
				lock.notifyAll();
			}
		}
	}

	public void requestStop() {
		synchronized (lock) {
			alive = false;
			lock.notifyAll();
		}
	}

	@Override
	public void run() {
		while (alive) {
			long now = System.currentTimeMillis();
			synchronized (lock) {
				long wait = nextRepaint - now;
				while (alive && !(repaintRequested && wait <= 0)) {
					try {
						if (wait > 0) {
							lock.wait(wait);
						} else {
							lock.wait();
						}
					} catch (InterruptedException e) {
					}
					now = System.currentTimeMillis();
					wait = nextRepaint - now;
				}
				if (!alive)
					break;
				repaintRequested = false;
				// Adaptive throttle: when painting is slow (big circuit, weak PC), wait
				// longer than the configured refresh period so the Swing thread and the
				// simulator thread are not starved. A frame that took P ms is followed
				// by at least 1.5*P ms without painting (about 40% duty cycle at most).
				double painted = canvas.getLastPaintNanos() / 1e6;
				nextRepaint = Math.round(now + Math.max(REPAINT_TIMESPAN, MIN_IDLE_FACTOR * painted));
			}
			canvas.repaint();
		}
	}

	public void setRefreshRate(int refreshrate) {
		REPAINT_TIMESPAN = 1000 / refreshrate;
	}
}
