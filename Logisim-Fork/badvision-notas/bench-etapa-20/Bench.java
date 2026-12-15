import java.awt.Graphics2D;import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import com.cburch.logisim.circuit.*;
import com.cburch.logisim.comp.*;
import com.cburch.logisim.comp.Component;
import com.cburch.logisim.data.*;
import com.cburch.logisim.file.*;
import com.cburch.logisim.instance.*;
import com.cburch.logisim.proj.Project;
import com.cburch.logisim.std.wiring.*;
import com.cburch.logisim.tools.*;

public class Bench {
    static LogisimFile file; static Project proj;
    static Library wiring, gates, memory;

    static ComponentFactory fac(Library lib, String name) {
        Tool t = lib.getTool(name);
        if (t == null) throw new RuntimeException("no tool " + name);
        return ((AddTool) t).getFactory();
    }

    static int tunN = 0;
    /** place component and put a tunnel with given net name on each end (null = leave open) */
    static Component place(Circuit c, ComponentFactory f, int x, int y, AttributeSet a, String... nets) {
        if (a == null) a = f.createAttributeSet();
        Component comp = f.createComponent(Location.create(x, y), a);
        CircuitMutation m = new CircuitMutation(c);
        m.add(comp);
        List<EndData> ends = comp.getEnds();
        for (int i = 0; i < nets.length && i < ends.size(); i++) {
            if (nets[i] == null) continue;
            AttributeSet ta = fac(wiring, "Tunnel").createAttributeSet();
            ta.setValue(StdAttr.LABEL, nets[i]);
            ta.setValue(StdAttr.FACING, Direction.WEST);
            Location l = ends.get(i).getLocation();
            m.add(fac(wiring, "Tunnel").createComponent(l, ta));
        }
        m.execute(proj);
        return comp;
    }
    @SuppressWarnings("unchecked") static AttributeSet gateAttrs(String n) {
        AttributeSet a = fac(gates, n).createAttributeSet();
        for (Attribute<?> at : a.getAttributes()) if (at.getName().equals("inputs")) a.setValue((Attribute<Integer>) at, 2);
        return a;
    }
    static void pin(Circuit c, int x, int y, boolean out, String label) {
        AttributeSet a = fac(wiring, "Pin").createAttributeSet();
        a.setValue(Pin.ATTR_TYPE, out);
        a.setValue(StdAttr.LABEL, label);
        a.setValue(StdAttr.FACING, out ? Direction.WEST : Direction.EAST);
        place(c, fac(wiring, "Pin"), x, y, a, label);
    }

    static void build(int units, int bits) throws Exception {
        Loader loader = new Loader(null);
        file = LogisimFile.createNew(loader);
        for (Library l : loader.getBuiltin().getLibraries()) {
            file.addLibrary(l);
        }
        proj = new Project(file);
        for (Library l : file.getLibraries()) {
            String n = l.getName();
            if (n.equals("Wiring")) wiring = l;
            if (n.equals("Gates")) gates = l;
            if (n.equals("Memory")) memory = l;
        }
        // Full adder
        Circuit fa = new Circuit("FA");
        file.addCircuit(fa);
        pin(fa, 50, 100, false, "a"); pin(fa, 50, 200, false, "b"); pin(fa, 50, 300, false, "ci");
        pin(fa, 900, 100, true, "s"); pin(fa, 900, 300, true, "co");
        place(fa, fac(gates, "XOR Gate"), 300, 100, gateAttrs("XOR Gate"), "x1", "a", "b");
        place(fa, fac(gates, "XOR Gate"), 500, 100, gateAttrs("XOR Gate"), "s", "x1", "ci");
        place(fa, fac(gates, "AND Gate"), 300, 300, gateAttrs("AND Gate"), "a1", "a", "b");
        place(fa, fac(gates, "AND Gate"), 500, 300, gateAttrs("AND Gate"), "a2", "x1", "ci");
        place(fa, fac(gates, "OR Gate"), 700, 300, gateAttrs("OR Gate"), "co", "a1", "a2");

        // Register+adder unit: A <= A + B ; B <= B + 1
        Circuit acc = new Circuit("ACC");
        file.addCircuit(acc);
        pin(acc, 50, 100, false, "clk"); pin(acc, 900, 100, true, "top");
        place(acc, fac(wiring, "Constant"), 100, 200, constAttr(0), "zero");
        place(acc, fac(wiring, "Constant"), 100, 300, constAttr(1), "one");
        for (int i = 0; i < bits; i++) {
            int y = 400 + i * 120;
            String ai = "A" + i, bi = "B" + i, sa = "sa" + i, sb = "sb" + i;
            String ca = "ca" + i, cb = "cb" + i;
            String ca1 = "ca" + (i + 1), cb1 = "cb" + (i + 1);
            if (i == 0) { ca = "zero"; cb = "one"; }
            Component sub1 = place(acc, fa.getSubcircuitFactory(), 400, y, null);
            hook(acc, sub1, new String[] { ai, bi, ca, sa, ca1 });
            Component sub2 = place(acc, fa.getSubcircuitFactory(), 700, y, null);
            hook(acc, sub2, new String[] { bi, "zero", cb, sb, cb1 });
            place(acc, fac(memory, "D Flip-Flop"), 1000, y, null, ai, null, "clk", sa);
            place(acc, fac(memory, "D Flip-Flop"), 1200, y, null, bi, null, "clk", sb);
        }
        place(acc, fac(gates, "Buffer"), 900, 100, null, "top", "A" + (bits - 1));
        file.getMainCircuit();
        Circuit main = file.getMainCircuit();
        AttributeSet clk = fac(wiring, "Clock").createAttributeSet();
        place(main, fac(wiring, "Clock"), 100, 100, clk, "clk");
        for (int u = 0; u < units; u++) {
            place(main, acc.getSubcircuitFactory(), 400 + (u % 8) * 300, 200 + (u / 8) * 400, null, "clk", "t" + u);
        }
    }
    static AttributeSet constAttr(int v) {
        AttributeSet a = fac(wiring, "Constant").createAttributeSet();
        a.setValue(Constant.ATTR_VALUE, v);
        return a;
    }
    /** connect a subcircuit instance's ends by tunnels: inputs (west, sorted by y), then outputs (east, sorted by y) */
    static void hook(Circuit c, Component sub, String[] names) {
        List<EndData> ends = new ArrayList<EndData>(sub.getEnds());
        List<EndData> west = new ArrayList<EndData>(), east = new ArrayList<EndData>();
        int minx = Integer.MAX_VALUE, maxx = Integer.MIN_VALUE;
        for (EndData e : ends) { minx = Math.min(minx, e.getLocation().getX()); maxx = Math.max(maxx, e.getLocation().getX()); }
        for (EndData e : ends) (e.getLocation().getX() == minx && minx != maxx ? west : east).add(e);
        Comparator<EndData> byY = new Comparator<EndData>() { public int compare(EndData a, EndData b) { return a.getLocation().getY() - b.getLocation().getY(); } };
        Collections.sort(west, byY); Collections.sort(east, byY);
        List<EndData> ordered = new ArrayList<EndData>(west); ordered.addAll(east);
        CircuitMutation m = new CircuitMutation(c);
        for (int i = 0; i < names.length; i++) {
            AttributeSet ta = fac(wiring, "Tunnel").createAttributeSet();
            ta.setValue(StdAttr.LABEL, names[i]);
            ta.setValue(StdAttr.FACING, ordered.get(i).getLocation().getX() == minx ? Direction.EAST : Direction.WEST);
            m.add(fac(wiring, "Tunnel").createComponent(ordered.get(i).getLocation(), ta));
        }
        m.execute(proj);
    }

    static long checksum(CircuitState s) {
        long h = 0;
        for (Component c : s.getCircuit().getNonWires()) {
            for (EndData e : c.getEnds()) {
                Value v = s.getValue(e.getLocation());
                long x = (v.toString().hashCode() * 31L + e.getLocation().getX() * 7919L + e.getLocation().getY()) * 0x9E3779B97F4A7C15L;
                x ^= (x >>> 29); h += x; // order independent
            }
        }
        for (CircuitState sub : s.getSubstates()) h += checksum(sub) * 31L + 17;
        return h;
    }
    static void loadrunMain(String[] args, int cycles) throws Exception {
        Loader ld = new Loader(null);
        LogisimFile f2 = LogisimFile.load(new java.io.File(args[4]), ld);
        Project pr = new Project(f2);
        pr.setCurrentCircuit(f2.getMainCircuit());
        pr.getSimulator().setIsTicking(false); pr.getSimulator().setIsRunning(false);
        CircuitState s2 = pr.getCircuitState();
        s2.getPropagator().propagate();
        long th = 7;
        for (int i = 0; i < cycles * 2; i++) { s2.getPropagator().tick(); s2.getPropagator().propagate(); th = th * 1099511628211L + checksum(s2); }
        System.out.println("LOADRUN " + Long.toHexString(th) + " comps=" + f2.getMainCircuit().getNonWires().size());
        System.exit(0);
    }
    static long used() { System.gc(); System.gc(); Runtime r = Runtime.getRuntime(); return (r.totalMemory() - r.freeMemory()); }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        int units = Integer.parseInt(args[0]);
        int bits = Integer.parseInt(args[1]);
        int cycles = Integer.parseInt(args[2]);
        String mode = args.length > 3 ? args[3] : "all";
        long m0 = used();
        if (mode.equals("loadrun")) { loadrunMain(args, cycles); }
        build(units, bits);
        Circuit main = file.getMainCircuit();
        proj.setCurrentCircuit(main);
        proj.getSimulator().setIsTicking(false);
        proj.getSimulator().setIsRunning(false);
        CircuitState st = proj.getCircuitState();
        Propagator p = st.getPropagator();
        System.out.println("components(main)=" + main.getNonWires().size());
        long t0 = System.nanoTime();
        p.propagate();
        System.out.println("init propagate ms=" + (System.nanoTime() - t0) / 1e6);
        long mem = used() - m0;
        System.out.println("heap after build+init MB=" + mem / 1048576.0);
        if (mode.equals("save")) {
            boolean ok = file.getLoader().save(file, new java.io.File(args[4]));
            System.out.println("saved=" + ok);
            System.exit(0);
        }
        if (mode.equals("loadrun")) {
            Loader ld = new Loader(null);
            LogisimFile f2 = LogisimFile.load(new java.io.File(args[4]), ld);
            Project pr = new Project(f2);
            pr.setCurrentCircuit(f2.getMainCircuit());
            pr.getSimulator().setIsTicking(false); pr.getSimulator().setIsRunning(false);
            CircuitState s2 = pr.getCircuitState();
            s2.getPropagator().propagate();
            long th = 7;
            for (int i = 0; i < cycles * 2; i++) { s2.getPropagator().tick(); s2.getPropagator().propagate(); th = th * 1099511628211L + checksum(s2); }
            System.out.println("LOADRUN " + Long.toHexString(th) + " comps=" + f2.getMainCircuit().getNonWires().size());
            System.exit(0);
        }
        if (mode.equals("png")) {
            String themeName = args[4], outPath = args[5];
            com.cburch.logisim.prefs.BadVisionTheme.apply(com.cburch.logisim.prefs.ThemeData.preset(themeName));
            Circuit demo = new Circuit("DEMO");
            file.addCircuit(demo);
            CircuitMutation dm = new CircuitMutation(demo);
            ComponentFactory andF = fac(gates, "AND Gate"), notF = fac(gates, "NOT Gate"), orF = fac(gates, "OR Gate");
            AttributeSet aa = gateAttrs("AND Gate");
            dm.add(andF.createComponent(Location.create(120, 100), aa));
            dm.add(fac(wiring, "Constant").createComponent(Location.create(60, 90), constAttr(1)));
            dm.add(fac(wiring, "Constant").createComponent(Location.create(60, 110), constAttr(1)));
            dm.add(Wire.create(Location.create(60, 90), Location.create(90, 90)));
            dm.add(Wire.create(Location.create(60, 110), Location.create(90, 110)));
            dm.add(Wire.create(Location.create(120, 100), Location.create(160, 100)));
            AttributeSet nt = notF.createAttributeSet();
            dm.add(notF.createComponent(Location.create(200, 100), nt));
            dm.add(Wire.create(Location.create(200, 100), Location.create(250, 100)));
            AttributeSet o1 = fac(wiring, "Pin").createAttributeSet(); o1.setValue(Pin.ATTR_TYPE, true); o1.setValue(StdAttr.FACING, Direction.WEST);
            dm.add(fac(wiring, "Pin").createComponent(Location.create(250, 100), o1));
            // 0 wire
            dm.add(fac(wiring, "Constant").createComponent(Location.create(60, 160), constAttr(0)));
            dm.add(Wire.create(Location.create(60, 160), Location.create(250, 160)));
            // conflict: two constants on one wire
            dm.add(fac(wiring, "Constant").createComponent(Location.create(60, 220), constAttr(1)));
            dm.add(fac(wiring, "Constant").createComponent(Location.create(250, 220), constAttr(0)));
            dm.add(Wire.create(Location.create(60, 220), Location.create(250, 220)));
            // 8 bit bus
            AttributeSet ca = fac(wiring, "Constant").createAttributeSet();
            for (Attribute<?> at : ca.getAttributes()) if (at.getName().equals("width")) ca.setValue((Attribute<BitWidth>) at, BitWidth.create(8));
            ca.setValue(Constant.ATTR_VALUE, 0xA5);
            dm.add(fac(wiring, "Constant").createComponent(Location.create(60, 280), ca));
            dm.add(Wire.create(Location.create(60, 280), Location.create(250, 280)));
            // flip-flop and mux (components with fills/text)
            dm.add(fac(memory, "D Flip-Flop").createComponent(Location.create(330, 100), fac(memory, "D Flip-Flop").createAttributeSet()));
            dm.add(fac(memory, "Register").createComponent(Location.create(330, 230), fac(memory, "Register").createAttributeSet()));
            dm.execute(proj);
            CircuitState ds = proj.getCircuitState(demo);
            ds.getPropagator().propagate();
            int W = 430, H = 330;
            BufferedImage img = new BufferedImage(W * 2 + 10, H, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(com.cburch.logisim.prefs.BadVisionTheme.BACKGROUND);
            g.fillRect(0, 0, img.getWidth(), H);
            Graphics2D g1 = (Graphics2D) g.create(0, 0, W, H);
            g1.setClip(0, 0, W, H);
            ComponentDrawContext c1 = new ComponentDrawContext(new javax.swing.JPanel(), demo, ds, g1, g1);
            demo.draw(c1, null);
            g1.dispose();
            // second panel: gates circuit part
            Circuit gc = null; for (Circuit c : file.getCircuits()) if (c.getName().equals("ACC")) gc = c;
            CircuitState sub = null; for (CircuitState s2 : st.getSubstates()) { sub = s2; break; }
            Graphics2D g2 = (Graphics2D) g.create(W + 10, 0, W, H);
            g2.setClip(0, 380, W, H);
            g2.translate(-0, -380);
            g2.setClip(0, 380, W, H);
            ComponentDrawContext c2 = new ComponentDrawContext(new javax.swing.JPanel(), gc, sub, g2, g2);
            gc.draw(c2, null);
            g2.dispose();
            g.dispose();
            javax.imageio.ImageIO.write(img, "png", new java.io.File(outPath));
            System.exit(0);
        }
        if (mode.equals("mem")) {
            for (int i = 0; i < cycles * 2; i++) { p.tick(); p.propagate(); }
            System.out.println("MEM heap MB=" + (used() - m0) / 1048576.0 + " ready");
            Thread.sleep(25000);
            System.exit(0);
        }
        if (mode.equals("trace")) {
            Circuit accC = null;
            for (Circuit c : file.getCircuits()) if (c.getName().equals("ACC")) accC = c;
            long th = 7;
            for (int i = 0; i < cycles * 2; i++) {
                if (i == 20) { // edit the circuit while simulating
                    place(accC, fac(gates, "XOR Gate"), 1500, 500, gateAttrs("XOR Gate"), "extra", "A0", "B1");
                    p.propagate();
                }
                if (i == 40) { // remove a flip-flop from the circuit
                    Component victim = null;
                    for (Component c : accC.getNonWires()) if (c.getFactory().getName().equals("D Flip-Flop")) {
                        // deterministic choice: lowest (y, x) location, independent of hash order
                        if (victim == null || c.getLocation().getY() < victim.getLocation().getY()
                            || (c.getLocation().getY() == victim.getLocation().getY() && c.getLocation().getX() < victim.getLocation().getX())) victim = c;
                    }
                    CircuitMutation m = new CircuitMutation(accC); m.remove(victim); m.execute(proj);
                    p.propagate();
                }
                p.tick(); p.propagate();
                th = th * 1099511628211L + checksum(st);
            }
            System.out.println("TRACE " + Long.toHexString(th));
            System.exit(0);
        }
        if (mode.equals("all") || mode.equals("sim")) {
            for (int warm = 0; warm < 3; warm++) {
                int n = warm < 2 ? Math.max(5, cycles / 5) : cycles;
                t0 = System.nanoTime();
                for (int i = 0; i < n * 2; i++) { p.tick(); p.propagate(); }
                double ms = (System.nanoTime() - t0) / 1e6;
                System.out.printf("sim run %d: %d cycles %.1f ms  => %.1f cycles/s%n", warm, n, ms, n / (ms / 1000));
            }
 System.out.println("CHECKSUM " + Long.toHexString(checksum(st)) + " ticks=" + p.getTickCount());
            System.out.println("heap after sim MB=" + (used() - m0) / 1048576.0);
        }
        if (mode.equals("all") || mode.equals("draw")) {
            Bounds b = main.getBounds();
            int W = Math.min(1600, b.getX() + b.getWidth() + 50), H = Math.min(1000, b.getY() + b.getHeight() + 50);
            BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
            for (int rep = 0; rep < 4; rep++) {
                int n = rep < 2 ? 3 : Integer.getInteger("reps", 20);
                t0 = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    Graphics2D g = img.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setClip(0, 0, W, H);
                    ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), main, st, g, g);
                    main.draw(ctx, null);
                    g.dispose();
                }
                System.out.printf("draw main (%dx%d, subcircuit boxes) rep %d: %.2f ms/frame%n", W, H, rep, (System.nanoTime() - t0) / 1e6 / n);
            }
            // draw the heavy inner circuit too
            Circuit acc = null;
            for (Circuit c : file.getCircuits()) if (c.getName().equals("ACC")) acc = c;
            CircuitState sub = null;
            for (CircuitState s : st.getSubstates()) { sub = s; break; }
            Bounds ab = acc.getBounds();
            int W2 = Math.min(1600, ab.getX() + ab.getWidth() + 20), H2 = Math.min(1200, ab.getY() + ab.getHeight() + 20);
            BufferedImage img2 = new BufferedImage(W2, H2, BufferedImage.TYPE_INT_ARGB);
            for (int rep = 0; rep < 4; rep++) {
                int n = rep < 2 ? 3 : Integer.getInteger("reps", 20);
                t0 = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    Graphics2D g = img2.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setClip(0, 0, W2, H2);
                    ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), acc, sub, g, g);
                    acc.draw(ctx, null);
                    g.dispose();
                }
                System.out.printf("draw ACC (%dx%d, ~%d comps) rep %d: %.2f ms/frame%n", W2, H2, acc.getNonWires().size(), rep, (System.nanoTime() - t0) / 1e6 / n);
            }
        }
        if (mode.equals("all") || mode.equals("draw")) {
            Circuit g = new Circuit("GATES");
            file.addCircuit(g);
            CircuitMutation m = new CircuitMutation(g);
            for (int i = 0; i < 40; i++) for (int j = 0; j < 20; j++) {
                String n = (j % 3 == 0) ? "AND Gate" : (j % 3 == 1) ? "NOT Gate" : "OR Gate";
                AttributeSet a = fac(gates, n).createAttributeSet();
                m.add(fac(gates, n).createComponent(Location.create(100 + i * 60, 100 + j * 50), a));
                m.add(Wire.create(Location.create(60 + i * 60, 90 + j * 50), Location.create(90 + i * 60, 90 + j * 50)));
                m.add(Wire.create(Location.create(60 + i * 60, 110 + j * 50), Location.create(90 + i * 60, 110 + j * 50)));
            }
            m.execute(proj);
            CircuitState gs = proj.getCircuitState(g);
            gs.getPropagator().propagate();
            Bounds gb = g.getBounds();
            int W3 = Math.min(1600, gb.getX() + gb.getWidth() + 20), H3 = Math.min(1100, gb.getY() + gb.getHeight() + 20);
            BufferedImage img3 = new BufferedImage(W3, H3, BufferedImage.TYPE_INT_ARGB);
            for (int rep = 0; rep < 4; rep++) {
                int n = rep < 2 ? 3 : Integer.getInteger("reps", 20);
                long t1 = System.nanoTime();
                for (int i = 0; i < n; i++) {
                    Graphics2D g2 = img3.createGraphics();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setClip(0, 0, W3, H3);
                    ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), g, gs, g2, g2);
                    g.draw(ctx, null);
                    g2.dispose();
                }
                System.out.printf("draw GATES (%dx%d, 800 gates+1600 wires) rep %d: %.2f ms/frame%n", W3, H3, rep, (System.nanoTime() - t1) / 1e6 / n);
            }
        }
        System.exit(0);
    }
}
