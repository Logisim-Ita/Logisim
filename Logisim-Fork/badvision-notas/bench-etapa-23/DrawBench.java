import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import com.cburch.logisim.circuit.*;
import com.cburch.logisim.comp.*;
import com.cburch.logisim.comp.Component;
import com.cburch.logisim.data.*;
import com.cburch.logisim.file.*;
import com.cburch.logisim.proj.Project;
import com.cburch.logisim.tools.*;

public class DrawBench {
    public static BufferedImage lastImage;
    static ComponentFactory fac(Library lib, String name) { return ((AddTool) lib.getTool(name)).getFactory(); }
    public static Runnable make(boolean theme, double scale) throws Exception {
        System.setProperty("java.awt.headless", "true");
        try {
            Class<?> ap = Class.forName("com.cburch.logisim.prefs.AppPreferences");
            Object mon = ap.getField("LOOK_AND_FEEL").get(null);
            String b = (String) ap.getField(theme ? "BADVISION" : "SYSTEM").get(null);
            Class.forName("com.cburch.logisim.prefs.PrefMonitor").getMethod("set", Object.class).invoke(mon, b);
        } catch (NoSuchFieldException t) { if (theme) System.out.println("(no BadVision theme in this build)"); }
        Loader loader = new Loader(null);
        final LogisimFile file = LogisimFile.createNew(loader);
        for (Library l : loader.getBuiltin().getLibraries()) file.addLibrary(l);
        Project proj = new Project(file);
        Library gates = null;
        for (Library l : file.getLibraries()) if (l.getName().equals("Gates")) gates = l;
        final Circuit g = new Circuit("GATES"); file.addCircuit(g);
        CircuitMutation m = new CircuitMutation(g);
        String[] names = {"AND Gate", "NOT Gate", "OR Gate", "XOR Gate", "NAND Gate", "Buffer"};
        for (int i = 0; i < 40; i++) for (int j = 0; j < 20; j++) {
            String n = names[(i + j) % names.length];
            AttributeSet at = fac(gates, n).createAttributeSet();
            m.add(fac(gates, n).createComponent(Location.create(100 + i * 60, 100 + j * 50), at));
            m.add(Wire.create(Location.create(60 + i * 60, 90 + j * 50), Location.create(90 + i * 60, 90 + j * 50)));
            m.add(Wire.create(Location.create(60 + i * 60, 110 + j * 50), Location.create(90 + i * 60, 110 + j * 50)));
        }
        m.execute(proj);
        final CircuitState gs = proj.getCircuitState(g);
        gs.getPropagator().propagate();
        Bounds gb = g.getBounds();
        final int W = (int) (Math.min(1600, gb.getX() + gb.getWidth() + 20) * scale), H = (int) (Math.min(1100, gb.getY() + gb.getHeight() + 20) * scale);
        final BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        final boolean th = theme; final double sc = scale;
        lastImage = img;
        return new Runnable() { public void run() {
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(th ? Color.DARK_GRAY : Color.WHITE); g2.fillRect(0, 0, W, H);
            g2.scale(sc, sc);
            g2.setClip(0, 0, (int) (W / sc), (int) (H / sc));
            ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), g, gs, g2, g2);
            g.draw(ctx, null);
            g2.dispose();
        }};
    }
    public static void main(String[] a) throws Exception {
        System.setProperty("java.awt.headless", "true");
        boolean theme = a[0].equals("on");
        String png = a.length > 1 && !a[1].equals("-") ? a[1] : null;
        int reps = a.length > 2 ? Integer.parseInt(a[2]) : 30;
        double scale = a.length > 3 ? Double.parseDouble(a[3]) : 1.0;
        if (theme) {
            Class<?> ap = Class.forName("com.cburch.logisim.prefs.AppPreferences");
            Object mon = ap.getField("LOOK_AND_FEEL").get(null);
            String b = (String) ap.getField("BADVISION").get(null);
            Class.forName("com.cburch.logisim.prefs.PrefMonitor").getMethod("set", Object.class).invoke(mon, b);
        }
        Loader loader = new Loader(null);
        LogisimFile file = LogisimFile.createNew(loader);
        for (Library l : loader.getBuiltin().getLibraries()) file.addLibrary(l);
        Project proj = new Project(file);
        Library gates = null;
        for (Library l : file.getLibraries()) if (l.getName().equals("Gates")) gates = l;
        Circuit g = new Circuit("GATES"); file.addCircuit(g);
        CircuitMutation m = new CircuitMutation(g);
        String[] names = {"AND Gate", "NOT Gate", "OR Gate", "XOR Gate", "NAND Gate", "Buffer"};
        for (int i = 0; i < 40; i++) for (int j = 0; j < 20; j++) {
            String n = names[(i + j) % names.length];
            AttributeSet at = fac(gates, n).createAttributeSet();
            m.add(fac(gates, n).createComponent(Location.create(100 + i * 60, 100 + j * 50), at));
            m.add(Wire.create(Location.create(60 + i * 60, 90 + j * 50), Location.create(90 + i * 60, 90 + j * 50)));
            m.add(Wire.create(Location.create(60 + i * 60, 110 + j * 50), Location.create(90 + i * 60, 110 + j * 50)));
        }
        m.execute(proj);
        CircuitState gs = proj.getCircuitState(g);
        gs.getPropagator().propagate();
        Bounds gb = g.getBounds();
        int W = (int) (Math.min(1600, gb.getX() + gb.getWidth() + 20) * scale), H = (int) (Math.min(1100, gb.getY() + gb.getHeight() + 20) * scale);
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        double best = 1e9, sum = 0; int cnt = 0;
        for (int rep = 0; rep < reps; rep++) {
            long t = java.lang.management.ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(theme ? Color.DARK_GRAY : Color.WHITE); g2.fillRect(0, 0, W, H);
            g2.scale(scale, scale);
            g2.setClip(0, 0, (int) (W / scale), (int) (H / scale));
            ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), g, gs, g2, g2);
            g.draw(ctx, null);
            g2.dispose();
            double ms = (java.lang.management.ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() - t) / 1e6;
            if (rep >= reps / 3) { best = Math.min(best, ms); sum += ms; cnt++; }
        }
        System.out.printf("theme=%s scale=%.1f  avg %.2f ms  best %.2f ms%n", a[0], scale, sum / cnt, best);
        if (png != null) javax.imageio.ImageIO.write(img, "png", new java.io.File(png));
        System.exit(0);
    }
}
