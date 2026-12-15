/*
 * Editable color theme for the BadVision look and feel.
 *
 * A theme is a base (dark/light FlatLaf) plus one color per "slot". Every slot
 * has a stable key (used in saved preferences and in exported theme files), a
 * group and a label for the editor. Missing slots in an imported theme fall
 * back to the default preset, so theme files stay valid when new slots appear.
 */
package com.cburch.logisim.prefs;

import java.awt.Color;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class ThemeData {
    /** One editable color. */
    public static final class Slot {
        public final String key;
        public final String group;
        public final String label;

        Slot(String key, String group, String label) {
            this.key = key;
            this.group = group;
            this.label = label;
        }
    }

    public static final String DEFAULT_NAME = "BadVision Midnight";
    public static final String CUSTOM_NAME = "Personalizado";

    public static final String G_UI = "Interface";
    public static final String G_GATES = "Portas";
    public static final String G_PLEX = "Multiplexadores e similares";
    public static final String G_MEM = "Memória e registradores";
    public static final String G_WIRES = "Fios e sinais";
    public static final String G_MISC = "Canvas";
    public static final String G_TUNNEL = "Túneis";

    public static final List<Slot> SLOTS;
    static {
        List<Slot> s = new ArrayList<Slot>();
        s.add(new Slot("BACKGROUND", G_UI, "Fundo da janela e do canvas"));
        s.add(new Slot("PANEL", G_UI, "Painéis e tabelas"));
        s.add(new Slot("PANEL_ALT", G_UI, "Campos, botões e linhas alternadas"));
        s.add(new Slot("BORDER", G_UI, "Bordas"));
        s.add(new Slot("TEXT", G_UI, "Texto"));
        s.add(new Slot("TEXT_SECONDARY", G_UI, "Texto secundário"));
        s.add(new Slot("PURPLE", G_UI, "Destaque (foco e alças de seleção)"));
        s.add(new Slot("PURPLE_DARK", G_UI, "Fundo de itens selecionados"));
        s.add(new Slot("LAVENDER", G_UI, "Títulos e ponteiro do slider"));
        s.add(new Slot("GATE_FILL", G_GATES, "Preenchimento das portas"));
        s.add(new Slot("GATE_FILL_ALT", G_GATES, "Preenchimento (NOT, buffer e detalhes)"));
        s.add(new Slot("OUTLINE_DEEP", G_GATES, "Contorno das portas e controles"));
        s.add(new Slot("PLEXER_FILL", G_PLEX, "Preenchimento"));
        s.add(new Slot("PLEXER_OUTLINE", G_PLEX, "Contorno"));
        s.add(new Slot("MEMORY_FILL", G_MEM, "Preenchimento"));
        s.add(new Slot("COMPONENT_TEXT", G_MEM, "Texto dentro dos componentes"));
        s.add(new Slot("WIRE_IDLE", G_WIRES, "Fio sem simulação"));
        s.add(new Slot("SIGNAL_TRUE", G_WIRES, "Sinal 1 (verdadeiro)"));
        s.add(new Slot("SIGNAL_FALSE", G_WIRES, "Sinal 0 (falso)"));
        s.add(new Slot("SIGNAL_UNKNOWN", G_WIRES, "Sinal desconhecido (X)"));
        s.add(new Slot("ERROR", G_WIRES, "Erro / conflito"));
        s.add(new Slot("SIGNAL_NIL", G_WIRES, "Sem sinal (flutuante)"));
        s.add(new Slot("SIGNAL_MULTI", G_WIRES, "Barramento (vários bits)"));
        s.add(new Slot("GRID_DOT", G_MISC, "Pontos da grade"));
        s.add(new Slot("TUNNEL_FILL", G_TUNNEL, "Preenchimento do túnel"));
        s.add(new Slot("TUNNEL_OUTLINE", G_TUNNEL, "Contorno do túnel"));
        s.add(new Slot("TUNNEL_TEXT", G_TUNNEL, "Texto do túnel"));
        SLOTS = Collections.unmodifiableList(s);
    }

    private final Map<String, Color> colors = new LinkedHashMap<String, Color>();
    private boolean dark = true;
    private String name;

    private ThemeData(String name, boolean dark) {
        this.name = name;
        this.dark = dark;
    }

    // ---------------------------------------------------------------- access

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isDark() { return dark; }
    public void setDark(boolean dark) { this.dark = dark; }

    public Color get(String key) {
        Color c = colors.get(key);
        if (c == null) throw new IllegalArgumentException("unknown theme slot " + key);
        return c;
    }

    public void set(String key, Color color) {
        if (!colors.containsKey(key)) throw new IllegalArgumentException("unknown theme slot " + key);
        colors.put(key, new Color(color.getRed(), color.getGreen(), color.getBlue()));
    }

    public ThemeData copy() {
        ThemeData t = new ThemeData(name, dark);
        t.colors.putAll(colors);
        return t;
    }

    public boolean sameColorsAs(ThemeData o) {
        return o != null && dark == o.dark && colors.equals(o.colors);
    }

    // --------------------------------------------------------------- presets

    private static ThemeData make(String name, boolean dark, String... hex) {
        // Presets list the first 24 slots; the tunnel slots keep the classic Logisim look
        // (white box, black outline, black text) unless a preset says otherwise.
        final String[] tunnelDefaults = { "FFFFFF", "000000", "000000" };
        if (hex.length != SLOTS.size() && hex.length != SLOTS.size() - tunnelDefaults.length)
            throw new IllegalStateException("preset " + name + " has " + hex.length + " colors, need " + SLOTS.size());
        ThemeData t = new ThemeData(name, dark);
        for (int i = 0; i < SLOTS.size(); i++) {
            String h = i < hex.length ? hex[i] : tunnelDefaults[i - (SLOTS.size() - tunnelDefaults.length)];
            t.colors.put(SLOTS.get(i).key, Color.decode("#" + h));
        }
        return t;
    }

    // Order follows SLOTS: BACKGROUND, PANEL, PANEL_ALT, BORDER, TEXT, TEXT_SECONDARY, PURPLE,
    // PURPLE_DARK, LAVENDER, GATE_FILL, GATE_FILL_ALT, OUTLINE_DEEP, PLEXER_FILL, PLEXER_OUTLINE,
    // MEMORY_FILL, COMPONENT_TEXT, WIRE_IDLE, SIGNAL_TRUE, SIGNAL_FALSE, SIGNAL_UNKNOWN, ERROR,
    // SIGNAL_NIL, SIGNAL_MULTI, GRID_DOT
    private static final String[] PRESET_NAMES = { DEFAULT_NAME, "Grafite", "Oceano", "Claro" };

    public static String[] presetNames() {
        return PRESET_NAMES.clone();
    }

    public static boolean isPresetName(String name) {
        for (String p : PRESET_NAMES) if (p.equals(name)) return true;
        return false;
    }

    /** Returns a fresh copy of the named preset, or null if there is no such preset. */
    public static ThemeData preset(String name) {
        // Nome antigo (antes do rename para BadVision): preferências salvas continuam válidas.
        if ("Badeline Midnight".equals(name)) name = DEFAULT_NAME;
        if (DEFAULT_NAME.equals(name)) {
            // These are exactly the original BadVision colors.
            return make(DEFAULT_NAME, true,
                "1E1E2E", "313244", "45475A", "45475A", "CDD6F4", "A6ADC8", "CBA6F7", "58427C", "CDD6F4",
                "58427C", "6E5A91", "181826", "45475A", "CBA6F7", "313146", "CDD6F4",
                "94E2D5", "A6E3A1", "89B4FA", "F9E2AF", "F38BA8", "6C7086", "A9B7C8", "45475A");
        }
        if ("Grafite".equals(name)) {
            return make("Grafite", true,
                "1B1D21", "25282D", "33373D", "3F444B", "E3E6EA", "9AA1AB", "6CB2FF", "2F5F94", "BFD9F5",
                "2F5F94", "3C78B8", "111316", "33373D", "6CB2FF", "22252A", "E3E6EA",
                "7FD6C2", "8FD98A", "6CB2FF", "F2D68A", "F28B82", "6B7280", "AEB8C6", "3A3F46");
        }
        if ("Oceano".equals(name)) {
            return make("Oceano", true,
                "0B1D2A", "12293A", "1C3A52", "25506F", "D6EAF5", "8FB1C7", "4FD1C5", "1F6F78", "CDEBF2",
                "1F6F78", "2A8A94", "06131C", "1C3A52", "4FD1C5", "0F2433", "D6EAF5",
                "63E6BE", "7EE08A", "5AB0FF", "F5D76E", "FF8A8A", "5B7A91", "9FC3D9", "25506F");
        }
        if ("Claro".equals(name)) {
            return make("Claro", false,
                "F3F4F8", "FFFFFF", "E6E8F0", "C8CCD8", "1F2230", "5B6073", "7C5CE0", "C9BDF5", "4B3F8F",
                "D9CFFA", "C2B4F2", "2B2740", "E6E8F0", "7C5CE0", "EEF0F7", "1F2230",
                "0E9F8A", "1E9E4A", "2563EB", "B7791F", "D6336C", "8A90A2", "4B5563", "C8CCD8");
        }
        return null;
    }

    public static ThemeData defaultTheme() {
        return preset(DEFAULT_NAME);
    }

    // ----------------------------------------------------------- persistence

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    /** Text form used both for preferences and for exported theme files (java.util.Properties syntax). */
    public String serialize() {
        StringBuilder out = new StringBuilder();
        out.append("#Logisim-ITA BadVision theme\n");
        String n = (name == null ? CUSTOM_NAME : name).replace('\n', ' ').replace('\r', ' ').replace("\\", "\\\\");
        out.append("name=").append(n).append('\n');
        out.append("base=").append(dark ? "dark" : "light").append('\n');
        for (Slot s : SLOTS) out.append(s.key).append('=').append(hex(colors.get(s.key))).append('\n');
        return out.toString();
    }

    /**
     * Parses text produced by {@link #serialize()}. Unknown keys are ignored and missing
     * slots take the default preset's value.
     *
     * @throws IllegalArgumentException if the text has no valid theme color at all
     */
    public static ThemeData parse(String text) {
        Properties p = new Properties();
        try {
            p.load(new StringReader(text));
        } catch (IOException e) {
            throw new IllegalArgumentException("Arquivo de tema inválido");
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Arquivo de tema inválido");
        }
        ThemeData base = defaultTheme();
        boolean dark = !"light".equalsIgnoreCase(p.getProperty("base", "dark").trim());
        ThemeData t = new ThemeData(p.getProperty("name", CUSTOM_NAME).trim(), dark);
        int found = 0;
        for (Slot s : SLOTS) {
            Color c = null;
            String v = p.getProperty(s.key);
            if (v != null) {
                try {
                    c = Color.decode(v.trim());
                    found++;
                } catch (NumberFormatException e) {
                    c = null;
                }
            }
            t.colors.put(s.key, c != null ? c : base.colors.get(s.key));
        }
        if (found == 0) throw new IllegalArgumentException("O arquivo não contém nenhuma cor de tema válida");
        if (t.name.length() == 0) t.name = CUSTOM_NAME;
        return t;
    }
}
