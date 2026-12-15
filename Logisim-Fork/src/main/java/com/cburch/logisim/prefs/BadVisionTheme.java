/*
 * BadVision Midnight theme for Logisim-ITA.
 * Neutral charcoal surfaces carry most of the interface; violet remains the
 * visual signature, while cool blue/green and amber are reserved for accents.
 */
package com.cburch.logisim.prefs;

import java.awt.Color;
import java.awt.Font;
import java.awt.Window;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

public final class BadVisionTheme {
    // All colors are filled in by apply(ThemeData). They are plain static fields (not
    // constants) so the theme can be changed at run time; painting code reads them on
    // every paint, so a repaint is enough to show a new theme. The defaults below are
    // set by the static block from the built-in "BadVision Midnight" preset.
    public static Color BACKGROUND, PANEL, PANEL_ALT, TABLE_ROW_ALT, TABLE_VALUE;
    public static Color PURPLE_DARK, PURPLE, LAVENDER, BORDER, OUTLINE_DEEP;
    public static Color GATE_FILL, GATE_FILL_ALT, GATE_OUTLINE, GATE_FILL_BUFFER;
    public static Color PLEXER_FILL, PLEXER_OUTLINE, PLEXER_TEXT, MEMORY_FILL, MEMORY_TEXT;
    public static Color MINT, BLUE, AMBER, ERROR, WIRE_IDLE;
    // Signal colors used by Value.getColor(); plain fields so painting a wire does not
    // allocate a new Color object on every call.
    public static Color SIGNAL_NIL, SIGNAL_TRUE, SIGNAL_MULTI;
    public static Color SLIDER_TRACK, SLIDER_THUMB, SLIDER_OUTLINE;
    public static Color GRID_DOT, HANDLE_FILL, HANDLE_OUTLINE;
    public static Color TEXT, TEXT_SECONDARY;
    public static Color TUNNEL_FILL, TUNNEL_OUTLINE, TUNNEL_TEXT;

    private static volatile boolean darkBase = true;

    // Bumped every time the colors change, so caches of pre-rendered drawings can tell
    // that they are stale.
    private static volatile int epoch = 0;

    public static int epoch() { return epoch; }

    static {
        apply(ThemeData.defaultTheme());
    }

    /** Copies a theme's colors into the public color fields (no UI refresh). */
    public static synchronized void apply(ThemeData t) {
        epoch++;
        BACKGROUND = t.get("BACKGROUND");
        PANEL = t.get("PANEL");
        PANEL_ALT = t.get("PANEL_ALT");
        TABLE_ROW_ALT = PANEL;
        TABLE_VALUE = PANEL_ALT;
        PURPLE_DARK = t.get("PURPLE_DARK");
        PURPLE = t.get("PURPLE");
        LAVENDER = t.get("LAVENDER");
        BORDER = t.get("BORDER");
        OUTLINE_DEEP = t.get("OUTLINE_DEEP");
        GATE_FILL = t.get("GATE_FILL");
        GATE_FILL_ALT = t.get("GATE_FILL_ALT");
        GATE_OUTLINE = OUTLINE_DEEP;
        GATE_FILL_BUFFER = GATE_FILL_ALT;
        PLEXER_FILL = t.get("PLEXER_FILL");
        PLEXER_OUTLINE = t.get("PLEXER_OUTLINE");
        MEMORY_FILL = t.get("MEMORY_FILL");
        PLEXER_TEXT = t.get("COMPONENT_TEXT");
        MEMORY_TEXT = PLEXER_TEXT;
        WIRE_IDLE = t.get("WIRE_IDLE");
        MINT = WIRE_IDLE;
        BLUE = t.get("SIGNAL_FALSE");
        AMBER = t.get("SIGNAL_UNKNOWN");
        ERROR = t.get("ERROR");
        SIGNAL_NIL = t.get("SIGNAL_NIL");
        SIGNAL_TRUE = t.get("SIGNAL_TRUE");
        SIGNAL_MULTI = t.get("SIGNAL_MULTI");
        SLIDER_TRACK = BLUE;
        SLIDER_THUMB = LAVENDER;
        SLIDER_OUTLINE = OUTLINE_DEEP;
        GRID_DOT = t.get("GRID_DOT");
        HANDLE_FILL = PURPLE;
        HANDLE_OUTLINE = LAVENDER;
        TEXT = t.get("TEXT");
        TEXT_SECONDARY = t.get("TEXT_SECONDARY");
        TUNNEL_FILL = t.get("TUNNEL_FILL");
        TUNNEL_OUTLINE = t.get("TUNNEL_OUTLINE");
        TUNNEL_TEXT = t.get("TUNNEL_TEXT");
        darkBase = t.isDark();
    }

    /** The theme chosen in the preferences (a preset name, or the saved custom theme). */
    public static ThemeData loadFromPreferences() {
        ThemeData t = null;
        try {
            String name = AppPreferences.BADVISION_THEME.get();
            if (ThemeData.CUSTOM_NAME.equals(name)) {
                String text = AppPreferences.BADVISION_THEME_CUSTOM.get();
                if (text != null && text.length() > 0) t = ThemeData.parse(text);
            } else {
                t = ThemeData.preset(name);
            }
        } catch (RuntimeException e) {
            t = null; // damaged preference: fall back to the default theme
        }
        return t != null ? t : ThemeData.defaultTheme();
    }

    /** Saves the theme in the preferences: a preset by name, anything else as the custom theme. */
    public static void saveToPreferences(ThemeData t) {
        ThemeData preset = ThemeData.isPresetName(t.getName()) ? ThemeData.preset(t.getName()) : null;
        if (preset != null && preset.sameColorsAs(t)) {
            AppPreferences.BADVISION_THEME.set(preset.getName());
        } else {
            ThemeData custom = t.copy();
            if (ThemeData.isPresetName(custom.getName())) custom.setName(ThemeData.CUSTOM_NAME);
            AppPreferences.BADVISION_THEME_CUSTOM.set(custom.serialize());
            AppPreferences.BADVISION_THEME.set(ThemeData.CUSTOM_NAME);
        }
    }

    private BadVisionTheme() { }

    /** The BadVision theme intentionally keeps Logisim's original circuit fonts. */
    public static Font getCircuitFont(float size) {
        return new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(1, Math.round(size)));
    }

    /** No font substitution: preserve the font selected by Logisim or the user. */
    public static Font resolveCircuitFont(Font requested) {
        return requested;
    }

    /** Preserve the original default label font and its original metrics. */
    public static Font getCircuitLabelFont(float size) {
        return new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(1, Math.round(size)));
    }

    public static Font resolveDefaultCircuitLabelFont(Font requested, Font defaultFont) {
        return requested;
    }

    public static boolean isActive() {
        return AppPreferences.BADVISION.equals(AppPreferences.LOOK_AND_FEEL.get());
    }

    public static void setup() throws Exception {
        apply(loadFromPreferences());
        installLookAndFeel();
    }

    private static void installLookAndFeel() throws Exception {
        UIManager.setLookAndFeel(darkBase ? new FlatDarkLaf() : new FlatLightLaf());
        applyPalette();
    }

    /**
     * Applies the theme saved in the preferences to the running application: colors,
     * look and feel and every open window. Must be called on the Swing thread.
     */
    public static void refreshLive() {
        try {
            apply(loadFromPreferences());
            if (isActive()) {
                installLookAndFeel();
                for (Window w : Window.getWindows()) {
                    SwingUtilities.updateComponentTreeUI(w);
                    w.repaint();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** Applies the BadVision Mocha colors; typography remains the Logisim default. */
    private static void applyPalette() {
        put("Panel.background", PANEL); put("Panel.foreground", TEXT);
        put("SplitPane.background", BACKGROUND);
        put("SplitPaneDivider.draggingColor", PURPLE); put("Label.foreground", TEXT);
        put("MenuBar.background", BACKGROUND); put("MenuBar.foreground", TEXT);
        put("Menu.background", PANEL); put("Menu.foreground", TEXT);
        put("Menu.selectionBackground", PURPLE_DARK); put("Menu.selectionForeground", TEXT);
        put("MenuItem.background", PANEL); put("MenuItem.foreground", TEXT);
        put("MenuItem.selectionBackground", PURPLE_DARK); put("MenuItem.selectionForeground", TEXT);
        put("MenuItem.disabledForeground", TEXT_SECONDARY);
        put("PopupMenu.background", PANEL); put("PopupMenu.foreground", TEXT);
        put("PopupMenu.borderColor", BORDER); put("Separator.foreground", BORDER);
        put("Tree.background", PANEL); put("Tree.foreground", TEXT);
        put("Tree.selectionBackground", PURPLE_DARK); put("Tree.selectionForeground", TEXT);
        put("Table.background", PANEL); put("Table.foreground", TEXT);
        put("Table.selectionBackground", PURPLE_DARK); put("Table.selectionForeground", TEXT);
        put("Table.gridColor", BORDER); put("TableHeader.background", PANEL_ALT);
        put("Table.alternateRowColor", TABLE_ROW_ALT);
        put("Table.focusCellBackground", TABLE_VALUE);
        put("Table.focusCellForeground", TEXT);
        put("Table.selectionInactiveBackground", PANEL_ALT);
        put("Table.selectionInactiveForeground", TEXT);
        put("Table.dropLineColor", PURPLE);
        put("TableHeader.foreground", TEXT); put("List.background", PANEL);
        put("List.foreground", TEXT); put("List.selectionBackground", PURPLE_DARK);
        put("List.selectionForeground", TEXT);
        put("TextField.background", PANEL_ALT); put("TextField.foreground", TEXT);
        put("TextArea.background", PANEL_ALT); put("TextArea.foreground", TEXT);
        put("TextPane.background", PANEL_ALT); put("TextPane.foreground", TEXT);
        put("EditorPane.background", PANEL_ALT); put("EditorPane.foreground", TEXT);
        put("ComboBox.background", PANEL_ALT); put("ComboBox.foreground", TEXT);
        put("Button.background", PANEL_ALT); put("Button.foreground", TEXT);
        put("CheckBox.background", PANEL); put("CheckBox.foreground", TEXT);
        put("RadioButton.background", PANEL); put("RadioButton.foreground", TEXT);
        put("TabbedPane.background", BACKGROUND); put("TabbedPane.foreground", TEXT);
        put("TabbedPane.selected", PANEL_ALT);
        put("Component.focusColor", PURPLE); put("Component.borderColor", BORDER);
        put("Component.focusedBorderColor", PURPLE);
        put("Component.selectionBackground", PURPLE_DARK);
        put("Component.selectionForeground", TEXT);
        put("Component.disabledForeground", TEXT_SECONDARY);
        put("TextComponent.selectionBackground", PURPLE_DARK);
        put("TextComponent.selectionForeground", TEXT);
        put("ScrollBar.thumb", PURPLE_DARK); put("ScrollBar.track", BACKGROUND);
        put("ScrollPane.background", PANEL); put("Viewport.background", PANEL);
        put("TitledBorder.titleColor", LAVENDER);
        put("ToolTip.background", PANEL_ALT); put("ToolTip.foreground", TEXT);
        put("OptionPane.background", PANEL); put("OptionPane.messageForeground", TEXT);
    }

    private static void put(String key, Color value) { UIManager.put(key, value); }
}
