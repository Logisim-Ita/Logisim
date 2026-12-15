/*
 * Editor for the BadVision theme: pick a preset or change any color, see a live
 * preview, import/export theme files and apply the result to the running app.
 */
package com.cburch.logisim.gui.prefs;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.cburch.logisim.prefs.AppPreferences;
import com.cburch.logisim.prefs.BadVisionTheme;
import com.cburch.logisim.prefs.ThemeData;

public class ThemeEditorDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    public static final String EXTENSION = "logisimtheme";

    private ThemeData draft;
    private boolean updating = false;

    private final JComboBox<String> presetBox = new JComboBox<String>();
    private final JComboBox<String> baseBox = new JComboBox<String>(new String[] { "Escuro", "Claro" });
    private final Map<String, JButton> swatches = new LinkedHashMap<String, JButton>();
    private final PreviewPanel preview = new PreviewPanel();

    public static void show(Component parent) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        ThemeEditorDialog d = new ThemeEditorDialog(owner);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    public ThemeEditorDialog(Window owner) {
        super(owner, "Personalizar tema BadVision", ModalityType.MODELESS);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        draft = BadVisionTheme.loadFromPreferences().copy();

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildTop(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(buildColorList(), JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(410, 440));
        root.add(scroll, BorderLayout.WEST);
        root.add(preview, BorderLayout.CENTER);
        root.add(buildButtons(), BorderLayout.SOUTH);
        setContentPane(root);

        syncControlsFromDraft();
        pack();
    }

    /** The panel shown in the dialog (exposed so it can be rendered without a window, e.g. in tests). */
    public JPanel getRootPanel() {
        return (JPanel) getContentPane();
    }

    // ------------------------------------------------------------------ build

    private JPanel buildTop() {
        for (String n : ThemeData.presetNames()) presetBox.addItem(n);
        presetBox.addItem(ThemeData.CUSTOM_NAME);
        presetBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (updating) return;
                String name = (String) presetBox.getSelectedItem();
                ThemeData p = ThemeData.preset(name);
                if (p != null) {
                    draft = p;
                    syncControlsFromDraft();
                }
            }
        });
        baseBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (updating) return;
                draft.setDark(baseBox.getSelectedIndex() == 0);
                markCustom();
            }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Predefinição:"));
        top.add(presetBox);
        top.add(new JLabel("Base dos controles:"));
        top.add(baseBox);
        return top;
    }

    private JPanel buildColorList() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        String group = null;
        for (final ThemeData.Slot slot : ThemeData.SLOTS) {
            if (!slot.group.equals(group)) {
                group = slot.group;
                JLabel h = new JLabel(group);
                h.setFont(h.getFont().deriveFont(Font.BOLD));
                gbc.gridx = 0;
                gbc.gridwidth = 2;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.insets = new Insets(gbc.gridy == 0 ? 0 : 12, 0, 4, 0);
                p.add(h, gbc);
                gbc.gridy++;
            }
            gbc.gridwidth = 1;
            gbc.insets = new Insets(1, 8, 1, 8);
            gbc.gridx = 0;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            p.add(new JLabel(slot.label), gbc);
            final JButton b = new JButton();
            b.setHorizontalAlignment(JButton.LEFT);
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(132, 24));
            b.setIconTextGap(6);
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    Color c = JColorChooser.showDialog(ThemeEditorDialog.this, slot.label, draft.get(slot.key));
                    if (c != null) {
                        draft.set(slot.key, c);
                        markCustom();
                    }
                }
            });
            swatches.put(slot.key, b);
            gbc.gridx = 1;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            p.add(b, gbc);
            gbc.gridy++;
        }
        // push everything to the top
        gbc.gridx = 0;
        gbc.weighty = 1;
        gbc.gridwidth = 2;
        p.add(new JLabel(), gbc);
        return p;
    }

    private JPanel buildButtons() {
        JButton imp = new JButton("Importar...");
        JButton exp = new JButton("Exportar...");
        JButton reset = new JButton("Restaurar padrão");
        JButton apply = new JButton("Aplicar");
        JButton close = new JButton("Fechar");
        imp.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doImport(); }
        });
        exp.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doExport(); }
        });
        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                draft = ThemeData.defaultTheme();
                syncControlsFromDraft();
            }
        });
        apply.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doApply(); }
        });
        close.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { dispose(); }
        });
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        left.add(imp);
        left.add(exp);
        left.add(reset);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.add(apply);
        right.add(close);
        JPanel p = new JPanel(new BorderLayout());
        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        getRootPane().setDefaultButton(apply);
        return p;
    }

    // ---------------------------------------------------------------- actions

    private void syncControlsFromDraft() {
        updating = true;
        try {
            for (Map.Entry<String, JButton> en : swatches.entrySet()) {
                Color c = draft.get(en.getKey());
                en.getValue().setIcon(new ColorIcon(c));
                en.getValue().setText(String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue()));
            }
            ThemeData preset = ThemeData.isPresetName(draft.getName()) ? ThemeData.preset(draft.getName()) : null;
            presetBox.setSelectedItem(preset != null && preset.sameColorsAs(draft) ? draft.getName()
                    : ThemeData.CUSTOM_NAME);
            baseBox.setSelectedIndex(draft.isDark() ? 0 : 1);
        } finally {
            updating = false;
        }
        preview.setTheme(draft);
    }

    /** Called after the user edits a color or the base: the draft is no longer a preset. */
    private void markCustom() {
        if (ThemeData.isPresetName(draft.getName())) draft.setName(ThemeData.CUSTOM_NAME);
        syncControlsFromDraft();
    }

    private void doApply() {
        BadVisionTheme.saveToPreferences(draft);
        // The theme only has an effect with the BadVision look and feel.
        AppPreferences.LOOK_AND_FEEL.set(AppPreferences.BADVISION);
        BadVisionTheme.refreshLive();
        // refreshLive updated every window, including this dialog; rebuild our own swatches' look
        SwingUtilities.updateComponentTreeUI(this);
        pack();
    }

    private void doExport() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Tema Logisim (*." + EXTENSION + ")", EXTENSION));
        fc.setSelectedFile(new File(safeFileName(draft.getName()) + "." + EXTENSION));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + EXTENSION)) f = new File(f.getParentFile(), f.getName() + "." + EXTENSION);
        if (f.exists() && JOptionPane.showConfirmDialog(this, "O arquivo " + f.getName() + " já existe. Substituir?",
                "Exportar tema", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Files.write(f.toPath(), draft.serialize().getBytes(UTF8));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível salvar o tema:\n" + ex.getMessage(), "Exportar tema",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doImport() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Tema Logisim (*." + EXTENSION + ")", EXTENSION));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            File f = fc.getSelectedFile();
            if (f.length() > 64 * 1024) throw new IllegalArgumentException("Arquivo grande demais para ser um tema");
            ThemeData t = ThemeData.parse(new String(Files.readAllBytes(f.toPath()), UTF8));
            if (ThemeData.isPresetName(t.getName())) {
                ThemeData p = ThemeData.preset(t.getName());
                if (!p.sameColorsAs(t)) t.setName(ThemeData.CUSTOM_NAME);
            }
            draft = t;
            syncControlsFromDraft();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível ler o arquivo:\n" + ex.getMessage(), "Importar tema",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Importar tema", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String safeFileName(String name) {
        String s = name == null ? "tema" : name.replaceAll("[^\\p{L}\\p{N} ._-]", "").trim();
        return s.length() == 0 ? "tema" : s;
    }

    // ------------------------------------------------------------------ pieces

    private static final class ColorIcon implements Icon {
        private final Color color;

        ColorIcon(Color c) { color = c; }

        public int getIconWidth() { return 34; }
        public int getIconHeight() { return 14; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillRect(x, y, getIconWidth(), getIconHeight());
            g.setColor(new Color(128, 128, 128));
            g.drawRect(x, y, getIconWidth() - 1, getIconHeight() - 1);
        }
    }

    /** Draws a small imaginary circuit and UI strip using the draft's colors (not the global theme). */
    static final class PreviewPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private ThemeData t = ThemeData.defaultTheme();

        PreviewPanel() {
            setPreferredSize(new Dimension(390, 440));
            setOpaque(false);
        }

        void setTheme(ThemeData theme) {
            t = theme.copy();
            repaint();
        }

        private Color c(String key) { return t.get(key); }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                paintPreview(g);
            } finally {
                g.dispose();
            }
        }

        private void paintPreview(Graphics2D g) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Font small = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
            Font bold = new Font(Font.SANS_SERIF, Font.BOLD, 12);

            // window frame
            g.setColor(c("BACKGROUND"));
            g.fillRoundRect(0, 0, w, h, 10, 10);
            g.setColor(c("BORDER"));
            g.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            // ---- canvas area
            int cx = 12, cy = 12, cw = w - 24, ch = 262;
            g.setColor(c("BACKGROUND"));
            g.fillRect(cx, cy, cw, ch);
            g.setColor(c("GRID_DOT"));
            for (int x = cx + 10; x < cx + cw; x += 15)
                for (int y = cy + 10; y < cy + ch; y += 15) g.fillRect(x, y, 1, 1);

            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // wires
            line(g, c("WIRE_IDLE"), cx + 15, cy + 40, cx + 70, cy + 40);
            line(g, c("SIGNAL_TRUE"), cx + 15, cy + 70, cx + 70, cy + 70);
            line(g, c("SIGNAL_FALSE"), cx + 105, cy + 55, cx + 150, cy + 55);
            line(g, c("SIGNAL_UNKNOWN"), cx + 186, cy + 55, cx + 230, cy + 55);
            line(g, c("ERROR"), cx + 15, cy + 110, cx + 100, cy + 110);
            line(g, c("SIGNAL_NIL"), cx + 15, cy + 140, cx + 100, cy + 140);
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            line(g, c("SIGNAL_MULTI"), cx + 15, cy + 175, cx + 235, cy + 175);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setFont(small);
            label(g, c("TEXT_SECONDARY"), "0 / 1 / X / erro / flutuante / barramento", cx + 15, cy + ch - 10);

            // AND gate (D shape) at x 70..105
            GeneralPath and = new GeneralPath();
            and.moveTo(cx + 70, cy + 33);
            and.lineTo(cx + 88, cy + 33);
            and.append(new Arc2D.Double(cx + 70, cy + 33, 36, 44, 90, -180, Arc2D.OPEN), true);
            and.lineTo(cx + 70, cy + 77);
            and.closePath();
            g.setColor(c("GATE_FILL"));
            g.fill(and);
            g.setColor(c("OUTLINE_DEEP"));
            g.draw(and);

            // NOT gate (triangle + bubble) at x 150..186
            GeneralPath not = new GeneralPath();
            not.moveTo(cx + 150, cy + 40);
            not.lineTo(cx + 150, cy + 70);
            not.lineTo(cx + 178, cy + 55);
            not.closePath();
            g.setColor(c("GATE_FILL_ALT"));
            g.fill(not);
            g.setColor(c("OUTLINE_DEEP"));
            g.draw(not);
            g.drawOval(cx + 178, cy + 52, 7, 7);

            // multiplexer
            Path2D mux = new Path2D.Double();
            int mx = cx + 250, my = cy + 25;
            mux.moveTo(mx, my);
            mux.lineTo(mx + 34, my + 14);
            mux.lineTo(mx + 34, my + 76);
            mux.lineTo(mx, my + 90);
            mux.closePath();
            g.setColor(c("PLEXER_FILL"));
            g.fill(mux);
            g.setColor(c("PLEXER_OUTLINE"));
            g.draw(mux);
            g.setFont(small);
            label(g, c("COMPONENT_TEXT"), "MUX", mx + 4, my + 50);

            // register
            int rx = cx + 255, ry = cy + 130;
            g.setColor(c("MEMORY_FILL"));
            g.fillRect(rx, ry, 70, 70);
            g.setColor(c("OUTLINE_DEEP"));
            g.drawRect(rx, ry, 70, 70);
            g.setFont(bold);
            label(g, c("COMPONENT_TEXT"), "REG", rx + 20, ry + 28);
            g.setFont(small);
            label(g, c("COMPONENT_TEXT"), "0x1F", rx + 21, ry + 48);

            // selection handles
            g.setStroke(new BasicStroke(1f));
            int[][] hs = { { cx + 70, cy + 33 }, { cx + 105, cy + 33 }, { cx + 70, cy + 77 }, { cx + 105, cy + 77 } };
            for (int[] p : hs) {
                g.setColor(c("PURPLE"));
                g.fillRect(p[0] - 3, p[1] - 3, 6, 6);
                g.setColor(c("LAVENDER"));
                g.drawRect(p[0] - 3, p[1] - 3, 6, 6);
            }
            // slider
            g.setColor(c("OUTLINE_DEEP"));
            g.fillRoundRect(cx + 130, cy + 215, 100, 8, 8, 8);
            g.setColor(c("SIGNAL_FALSE"));
            g.fillRoundRect(cx + 131, cy + 216, 62, 6, 6, 6);
            g.setColor(c("LAVENDER"));
            g.fillOval(cx + 186, cy + 211, 16, 16);
            g.setColor(c("OUTLINE_DEEP"));
            g.drawOval(cx + 186, cy + 211, 16, 16);

            // ---- interface strip
            int ux = 12, uy = cy + ch + 12, uw = w - 24, uh = h - uy - 12;
            g.setColor(c("PANEL"));
            g.fillRect(ux, uy, uw, uh);
            g.setColor(c("BORDER"));
            g.drawRect(ux, uy, uw - 1, uh - 1);
            g.setFont(bold);
            label(g, c("LAVENDER"), "Propriedades", ux + 10, uy + 20);
            // alternate rows
            g.setColor(c("PANEL_ALT"));
            g.fillRect(ux + 1, uy + 28, uw - 2, 22);
            g.setColor(c("PURPLE_DARK"));
            g.fillRect(ux + 1, uy + 72, uw - 2, 22);
            g.setFont(small);
            label(g, c("TEXT"), "Bits de dados", ux + 10, uy + 43);
            label(g, c("TEXT"), "32", ux + uw - 40, uy + 43);
            label(g, c("TEXT_SECONDARY"), "Habilitar escrita", ux + 10, uy + 65);
            label(g, c("TEXT"), "Item selecionado", ux + 10, uy + 87);
            // button with focus ring
            int bx = ux + uw - 110, by = uy + uh - 34;
            g.setColor(c("PANEL_ALT"));
            g.fill(new RoundRectangle2D.Double(bx, by, 98, 24, 8, 8));
            g.setColor(c("PURPLE"));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new RoundRectangle2D.Double(bx, by, 98, 24, 8, 8));
            FontMetrics fm = g.getFontMetrics();
            String bt = "Botão";
            label(g, c("TEXT"), bt, bx + (98 - fm.stringWidth(bt)) / 2, by + 16);
        }

        private static void line(Graphics2D g, Color col, int x1, int y1, int x2, int y2) {
            g.setColor(col);
            g.drawLine(x1, y1, x2, y2);
        }

        private static void label(Graphics2D g, Color col, String s, int x, int y) {
            g.setColor(col);
            g.drawString(s, x, y);
        }
    }
}
