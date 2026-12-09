package com.cburch.logisim.gui.prefs;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import com.cburch.logisim.prefs.*;

public class ThemeCheck {
    static int fails = 0;
    static void check(boolean ok, String what) { System.out.println((ok ? "OK   " : "FAIL ") + what); if (!ok) fails++; }

    public static void main(String[] a) throws Exception {
        String out = a[1];
        // 1. default theme == original BadVision constants
        URLClassLoader old = new URLClassLoader(new URL[] { new File(a[0]).toURI().toURL() }, ClassLoader.getSystemClassLoader().getParent());
        Class<?> oldC = old.loadClass("com.cburch.logisim.prefs.BadVisionTheme");
        Class<?> newC = BadVisionTheme.class;
        int n = 0, bad = 0;
        for (Field f : oldC.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) || f.getType() != Color.class) continue;
            Color co = (Color) f.get(null);
            Color cn = (Color) newC.getField(f.getName()).get(null);
            n++;
            if (!co.equals(cn)) { bad++; System.out.println("  differs: " + f.getName() + " " + co + " vs " + cn); }
        }
        check(bad == 0 && n == 32, "default theme identical to original BadVision colors (" + n + " color fields compared)");

        // 2. serialize / parse round trip for every preset
        for (String p : ThemeData.presetNames()) {
            ThemeData t = ThemeData.preset(p);
            ThemeData r = ThemeData.parse(t.serialize());
            check(t.sameColorsAs(r) && r.getName().equals(p), "round trip preset " + p);
        }
        // 3. partial / invalid files
        ThemeData part = ThemeData.parse("name=Meu\nbase=light\nTEXT=#112233\nlixo=1\nPANEL=zzz\n");
        check(part.get("TEXT").equals(new Color(0x11, 0x22, 0x33)) && !part.isDark()
                && part.get("PANEL").equals(ThemeData.defaultTheme().get("PANEL")), "partial theme: valid slot kept, bad slot falls back, unknown ignored");
        try { ThemeData.parse("isto nao e um tema"); check(false, "invalid file rejected"); }
        catch (IllegalArgumentException e) { check(true, "invalid file rejected: " + e.getMessage()); }
        ThemeData weird = ThemeData.defaultTheme(); weird.setName("Tema \\ ção"); 
        check(ThemeData.parse(weird.serialize()).getName().equals("Tema \\ ção"), "name with backslash/accents survives round trip");

        // 4. apply() changes the public fields; default restores them
        BadVisionTheme.apply(ThemeData.preset("Claro"));
        check(BadVisionTheme.BACKGROUND.equals(ThemeData.preset("Claro").get("BACKGROUND")) && BadVisionTheme.SIGNAL_TRUE.equals(ThemeData.preset("Claro").get("SIGNAL_TRUE")), "apply(Claro) updates fields");
        BadVisionTheme.apply(ThemeData.defaultTheme());
        check(BadVisionTheme.BACKGROUND.equals(new Color(0x1E1E2E)), "apply(default) restores");

        // 5. render previews
        for (String p : ThemeData.presetNames()) {
            ThemeData t = ThemeData.preset(p);
            ThemeEditorDialog.PreviewPanel pp = new ThemeEditorDialog.PreviewPanel();
            pp.setTheme(t);
            pp.setSize(390, 440);
            BufferedImage img = new BufferedImage(390, 440, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics(); pp.paint(g); g.dispose();
            ImageIO.write(img, "png", new File(out, "preview_" + p.replace(' ', '_') + ".png"));
        }
        // 6. the real dialog (needs a display: run under Xvfb)
        SwingUtilities.invokeAndWait(new Runnable() { public void run() {
            try {
                ThemeEditorDialog d = new ThemeEditorDialog(null);
                JPanel root = d.getRootPanel();
                root.setSize(root.getPreferredSize());
                root.doLayout();
                layoutAll(root);
                BufferedImage img = new BufferedImage(root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics(); g.setColor(Color.WHITE); g.fillRect(0,0,img.getWidth(),img.getHeight()); root.paint(g); g.dispose();
                ImageIO.write(img, "png", new File(out, "dialog.png"));
                System.out.println("dialog size " + root.getWidth() + "x" + root.getHeight());
            } catch (Exception e) { e.printStackTrace(); fails++; }
        }});
        // 7. apply flow through the real dialog, real java.util.prefs and live refresh
        SwingUtilities.invokeAndWait(new Runnable() { public void run() {
            try {
                ThemeEditorDialog d = new ThemeEditorDialog(null);
                JPanel root = d.getRootPanel();
                JComboBox<?> combo = findCombo(root, "Claro");
                combo.setSelectedItem("Claro");
                findButton(root, "Aplicar").doClick();
                check("Claro".equals(AppPreferences.BADVISION_THEME.get()) && BadVisionTheme.BACKGROUND.equals(ThemeData.preset("Claro").get("BACKGROUND")),
                        "Aplicar with preset: pref=" + AppPreferences.BADVISION_THEME.get() + " and live colors updated");
                // custom edit
                Field df = ThemeEditorDialog.class.getDeclaredField("draft"); df.setAccessible(true);
                ThemeData dr = (ThemeData) df.get(d); dr.set("WIRE_IDLE", new Color(1, 2, 3));
                java.lang.reflect.Method mc = ThemeEditorDialog.class.getDeclaredMethod("markCustom"); mc.setAccessible(true); mc.invoke(d);
                check(ThemeData.CUSTOM_NAME.equals(combo.getSelectedItem()), "editing a color switches the preset box to Personalizado");
                findButton(root, "Aplicar").doClick();
                check(ThemeData.CUSTOM_NAME.equals(AppPreferences.BADVISION_THEME.get()) && BadVisionTheme.WIRE_IDLE.equals(new Color(1, 2, 3)),
                        "Aplicar with custom colors saved + applied live");
                check(BadVisionTheme.loadFromPreferences().get("WIRE_IDLE").equals(new Color(1, 2, 3)), "custom theme reloads from preferences");
                // damaged preference falls back to default
                AppPreferences.BADVISION_THEME_CUSTOM.set("lixo");
                check(BadVisionTheme.loadFromPreferences().sameColorsAs(ThemeData.defaultTheme()), "damaged custom preference falls back to default theme");
                // restore
                AppPreferences.BADVISION_THEME.set(ThemeData.DEFAULT_NAME);
                AppPreferences.BADVISION_THEME_CUSTOM.set("");
                BadVisionTheme.refreshLive();
                check(BadVisionTheme.BACKGROUND.equals(new Color(0x1E1E2E)), "restored default after test");
            } catch (Throwable e) { e.printStackTrace(); fails++; }
        }});
        System.out.println(fails == 0 ? "ALL OK" : fails + " FAILURES");
        System.exit(fails == 0 ? 0 : 1);
    }
    static JButton findButton(Container c, String text) {
        for (Component k : c.getComponents()) {
            if (k instanceof JButton && text.equals(((JButton) k).getText())) return (JButton) k;
            if (k instanceof Container) { JButton b = findButton((Container) k, text); if (b != null) return b; }
        }
        return null;
    }
    static JComboBox<?> findCombo(Container c, String item) {
        for (Component k : c.getComponents()) {
            if (k instanceof JComboBox) { JComboBox<?> cb = (JComboBox<?>) k; for (int i = 0; i < cb.getItemCount(); i++) if (item.equals(cb.getItemAt(i))) return cb; }
            if (k instanceof Container) { JComboBox<?> b = findCombo((Container) k, item); if (b != null) return b; }
        }
        return null;
    }
    static void layoutAll(Container c) { c.doLayout(); for (Component k : c.getComponents()) if (k instanceof Container) layoutAll((Container) k); }
}
