package cabmanagement;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class UITheme {

    public static final Color PRIMARY = new Color(24, 24, 27);         // deep charcoal / taxi black
    public static final Color PRIMARY_HOVER = new Color(48, 48, 54);
    public static final Color ACCENT = new Color(245, 196, 0);         // taxi amber yellow
    public static final Color ACCENT_HOVER = new Color(224, 178, 0);
    public static final Color BACKGROUND = new Color(249, 247, 241);   // warm off-white
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(244, 244, 245);
    public static final Color TEXT = new Color(39, 39, 42);
    public static final Color MUTED = new Color(113, 113, 122);
    public static final Color BORDER = new Color(212, 212, 216);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color SUCCESS_HOVER = new Color(21, 128, 61);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_HOVER = new Color(185, 28, 28);
    public static final Color GHOST_BG = new Color(244, 244, 245);
    public static final Color GHOST_HOVER = new Color(228, 228, 231);

    private static final String FONT_FAMILY = resolveFontFamily();

    public static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font SECTION_FONT = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font BUTTON_FONT = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font LABEL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font LABEL_BOLD_FONT = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font STAT_VALUE_FONT = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font STAT_LABEL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_FONT = new Font(FONT_FAMILY, Font.PLAIN, 12);

    private UITheme() {
    }

    private static String resolveFontFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        ));
        String[] preferred = {"Segoe UI", "Helvetica Neue", "Arial", "SansSerif"};
        for (String name : preferred) {
            if (available.contains(name)) {
                return name;
            }
        }
        return Font.SANS_SERIF;
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("OptionPane.messageFont", LABEL_FONT);
        UIManager.put("OptionPane.buttonFont", BUTTON_FONT);
        UIManager.put("ComboBox.font", LABEL_FONT);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Table.selectionBackground", new Color(254, 240, 138));
        UIManager.put("Table.selectionForeground", PRIMARY);
    }

    public static void styleFrame(JFrame frame) {
        frame.getContentPane().setBackground(BACKGROUND);
    }

    public static JPanel headerBar(String titleText, String subtitleText) {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, ACCENT),
                BorderFactory.createEmptyBorder(18, 24, 18, 24)
        ));

        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(subtitleText, SwingConstants.CENTER);
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(new Color(212, 212, 216));

        header.add(title, BorderLayout.CENTER);
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }

    public static JPanel createStatCard(String labelText, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                )
        ));

        valueLabel.setFont(STAT_VALUE_FONT);
        valueLabel.setForeground(PRIMARY);

        JLabel label = new JLabel(labelText);
        label.setFont(STAT_LABEL_FONT);
        label.setForeground(MUTED);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(label, BorderLayout.SOUTH);
        return card;
    }

    public static JButton primaryButton(String text) {
        return createButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, null);
    }

    public static JButton accentButton(String text) {
        return createButton(text, ACCENT, ACCENT_HOVER, PRIMARY, BorderFactory.createLineBorder(new Color(217, 170, 0), 1));
    }

    public static JButton successButton(String text) {
        return createButton(text, SUCCESS, SUCCESS_HOVER, Color.WHITE, null);
    }

    public static JButton dangerButton(String text) {
        return createButton(text, DANGER, DANGER_HOVER, Color.WHITE, null);
    }

    public static JButton ghostButton(String text) {
        return createButton(text, GHOST_BG, GHOST_HOVER, TEXT, BorderFactory.createLineBorder(BORDER, 1));
    }

    private static JButton createButton(String text, Color bg, Color hoverBg, Color fg, Border border) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Border padding = BorderFactory.createEmptyBorder(9, 16, 9, 16);
        button.setBorder(border == null ? padding : BorderFactory.createCompoundBorder(border, padding));
        button.setBorderPainted(border != null);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
        return button;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_BOLD_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel statusLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(SUCCESS);
        return label;
    }

    public static void styleField(JTextField field) {
        field.setFont(LABEL_FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    public static void styleReadOnlyField(JTextField field) {
        styleField(field);
        field.setEditable(false);
        field.setBackground(SURFACE_ALT);
        field.setForeground(MUTED);
    }

    public static void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(LABEL_FONT);
        comboBox.setBackground(SURFACE);
        comboBox.setForeground(TEXT);
    }

    public static void styleTable(JTable table) {
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(LABEL_BOLD_FONT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(30);
        table.setFont(LABEL_FONT);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setGridColor(new Color(228, 228, 231));
        table.setShowGrid(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
    }

    public static JScrollPane styleScrollPane(JTable table, String title) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(SURFACE);
        scroll.setBackground(SURFACE);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                title,
                0,
                0,
                LABEL_BOLD_FONT,
                PRIMARY
        ));
        return scroll;
    }

    public static Border titledSectionBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER, 1),
                        title,
                        0,
                        0,
                        LABEL_BOLD_FONT,
                        PRIMARY
                ),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );
    }
}
