import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;
import com.cburch.logisim.circuit.*;
import com.cburch.logisim.comp.*;
import com.cburch.logisim.comp.Component;
import com.cburch.logisim.data.*;
import com.cburch.logisim.file.*;
import com.cburch.logisim.instance.*;
import com.cburch.logisim.proj.Project;
import com.cburch.logisim.tools.*;

/** args: theme(on|off) zoom fracOffset out.png [aa=on|off] */
public class Verify {
    @SuppressWarnings({"unchecked","rawtypes"})
    static void at(AttributeSet a, Attribute x, Object v) { a.setValue(x, v); }
    @SuppressWarnings({"unchecked","rawtypes"})
    public static void main(String[] a) throws Exception {
        System.setProperty("java.awt.headless", "true");
        boolean theme = a[0].equals("on"); double zoom = Double.parseDouble(a[1]); double frac = Double.parseDouble(a[2]);
        boolean aa = a.length < 5 || a[4].equals("on");
        try {
            Class<?> ap = Class.forName("com.cburch.logisim.prefs.AppPreferences");
            Object mon = ap.getField("LOOK_AND_FEEL").get(null);
            String b = (String) ap.getField(theme ? "BADVISION" : "SYSTEM").get(null);
            Class.forName("com.cburch.logisim.prefs.PrefMonitor").getMethod("set", Object.class).invoke(mon, b);
        } catch (NoSuchFieldException t) { }
        Loader loader = new Loader(null);
        LogisimFile file = LogisimFile.createNew(loader);
        for (Library l : loader.getBuiltin().getLibraries()) file.addLibrary(l);
        Project proj = new Project(file);
        Library gates = null;
        for (Library l : file.getLibraries()) if (l.getName().equals("Gates")) gates = l;
        Circuit c = new Circuit("V"); file.addCircuit(c);
        CircuitMutation m = new CircuitMutation(c);
        String[] names = {"AND Gate","OR Gate","NOT Gate","XOR Gate","NAND Gate","NOR Gate","XNOR Gate","Buffer","Controlled Buffer","Controlled Inverter","Odd Parity","Even Parity"};
        Direction[] dirs = {Direction.EAST, Direction.NORTH, Direction.WEST, Direction.SOUTH};
        int idx = 0, COLS = 16, SP = 150;
        for (String n : names) for (Direction d : dirs) for (int sz = 0; sz < 3; sz++) for (int inp : new int[]{2, 5}) for (int neg = 0; neg < 2; neg++) {
            Tool t = gates.getTool(n); if (t == null) continue;
            ComponentFactory f = ((AddTool) t).getFactory();
            AttributeSet at = f.createAttributeSet();
            for (Attribute<?> x : at.getAttributes()) {
                String an = x.getName();
                if (an.equals("facing")) at.setValue((Attribute) x, d);
                else if (an.equals("size")) { Field vf = x.getClass().getDeclaredField("vals"); vf.setAccessible(true); Object[] vals = (Object[]) vf.get(x); at.setValue((Attribute) x, vals[Math.min(sz, vals.length - 1)]); }
                else if (an.equals("inputs")) at.setValue((Attribute) x, Integer.valueOf(inp));
                else if (an.equals("negate0") && neg == 1) at.setValue((Attribute) x, Boolean.TRUE);
            }
            m.add(f.createComponent(Location.create(100 + (idx % COLS) * SP, 100 + (idx / COLS) * SP), at));
            idx++;
        }
        // wires of many lengths/directions, some driven by constants, with T junctions
        Library wiring = null;
        for (Library l : file.getLibraries()) if (l.getName().equals("Wiring")) wiring = l;
        ComponentFactory constF = ((AddTool) wiring.getTool("Constant")).getFactory();
        int wy = 100 + ((idx + COLS - 1) / COLS) * SP + 40;
        for (int k = 0; k < 60; k++) {
            int len = 10 + (k * 37) % 300; int x = 100 + (k % 10) * 330, y = wy + (k / 10) * 90;
            if (k % 3 == 0) { // constant driven
                AttributeSet ca = constF.createAttributeSet();
                for (Attribute<?> x2 : ca.getAttributes()) if (x2.getName().equals("value")) at(ca, x2, (k % 2 == 0) ? 1 : 0);
                m.add(constF.createComponent(Location.create(x, y), ca));
            }
            if (k % 2 == 0) { m.add(Wire.create(Location.create(x, y), Location.create(x + len, y))); }
            else { m.add(Wire.create(Location.create(x + len, y), Location.create(x, y))); }
            if (k % 4 == 0) m.add(Wire.create(Location.create(x + len / 2 / 10 * 10 + 10, y), Location.create(x + len / 2 / 10 * 10 + 10, y + 40)));
            if (k % 5 == 1) m.add(Wire.create(Location.create(x, y + 20), Location.create(x, y + 20 + len)));
        }
        m.execute(proj);
        CircuitState cs = proj.getCircuitState(c);
        cs.getPropagator().propagate();
        Bounds b = c.getBounds();
        int W = (int) ((b.getX() + b.getWidth() + 60) * zoom), H = (int) ((b.getY() + b.getHeight() + 60) * zoom);
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        for (int pass = 0; pass < 2; pass++) {
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
            g2.setColor(theme ? new Color(0x1e1e2e) : Color.WHITE); g2.fillRect(0, 0, W, H);
            g2.translate(frac, frac * 0.5);
            g2.scale(zoom, zoom);
            ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), c, cs, g2, g2);
            c.draw(ctx, null);
            g2.dispose();
        }
        if (a.length > 5) { // switch theme at run time, draw again (cache must not serve stale colors)
            com.cburch.logisim.prefs.BadVisionTheme.apply(com.cburch.logisim.prefs.ThemeData.preset(a[5]));
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.GRAY); g2.fillRect(0, 0, W, H);
            g2.translate(frac, frac * 0.5); g2.scale(zoom, zoom);
            ComponentDrawContext ctx = new ComponentDrawContext(new javax.swing.JPanel(), c, cs, g2, g2);
            c.draw(ctx, null); g2.dispose();
        }
        System.out.println("gates=" + idx + " image " + W + "x" + H);
        javax.imageio.ImageIO.write(img, "png", new java.io.File(a[3]));
        System.exit(0);
    }
}
