package crs.gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * UI styling constants and methods for the CRS application.
 * Contains colors, fonts, and helper methods for consistent styling.
 */
public class UIStyle {

    // ==================== APP COLORS ====================

    // Backgrounds
    public static final Color BG_BASE = new Color(248, 250, 252);
    public static final Color BG_SURFACE = new Color(255, 255, 255);
    public static final Color BG_ELEVATED = new Color(241, 245, 249);

    // Primary Color (Indigo)
    public static final Color PRIMARY = new Color(99, 102, 241);
    public static final Color PRIMARY_HOVER = new Color(79, 70, 229);
    public static final Color PRIMARY_LIGHT = new Color(238, 242, 255);

    // Status Colors
    public static final Color SUCCESS = new Color(16, 185, 129);
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color ERROR = new Color(239, 68, 68);

    // Navigation Colors
    public static final Color NAV_BG = new Color(30, 41, 59);
    public static final Color NAV_HOVER = new Color(51, 65, 85);
    public static final Color NAV_ACTIVE = PRIMARY;

    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(30, 41, 59);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);
    public static final Color TEXT_ON_PRIMARY = Color.WHITE;

    // Border Colors
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color BORDER_FOCUS = PRIMARY;

    // Table Colors
    public static final Color TABLE_HEADER = new Color(241, 245, 249);
    public static final Color TABLE_ROW_ALT = new Color(248, 250, 252);
    public static final Color TABLE_HOVER = PRIMARY_LIGHT;

    // Compatibility aliases
    public static final Color BG_MAIN = BG_BASE;
    public static final Color BG_PANEL = BG_SURFACE;
    public static final Color ACCENT = PRIMARY;
    public static final Color ACCENT_HOVER = PRIMARY_HOVER;
    public static final Color NAVY = NAV_BG;
    public static final Color NAVY_HOVER = NAV_HOVER;
    public static final Color BORDER_GRAY = BORDER;
    public static final Color BORDER_SUBTLE = BORDER;

    // ==================== FONTS ====================

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_CARD_VALUE = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_SMALL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_CAPTION = new Font("Segoe UI", Font.PLAIN, 12);

    // Compatibility aliases
    public static final Font TITLE_FONT = FONT_TITLE;
    public static final Font SUBTITLE_FONT = FONT_BODY;
    public static final Font CARD_VALUE_FONT = FONT_CARD_VALUE;

    // ==================== SPACING ====================

    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 16;
    public static final int SPACE_LG = 24;
    public static final int SPACE_XL = 32;

    // ==================== STYLING METHODS ====================

    /**
     * Apply background color to a component.
     */
    public static void applyDarkBackground(JComponent comp) {
        comp.setBackground(BG_BASE);
        comp.setForeground(TEXT_PRIMARY);
    }

    /**
     * Style a text field.
     */
    public static void styleTextField(JTextField field) {
        field.setBackground(BG_SURFACE);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setFont(FONT_BODY_SMALL);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    /**
     * Style a text area.
     */
    public static void styleTextArea(JTextArea area) {
        area.setBackground(BG_SURFACE);
        area.setForeground(TEXT_PRIMARY);
        area.setCaretColor(PRIMARY);
        area.setFont(FONT_BODY_SMALL);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(SPACE_SM, SPACE_SM, SPACE_SM, SPACE_SM));
    }

    /**
     * Style a label.
     */
    public static void styleLabel(JLabel label, boolean isBold) {
        label.setForeground(TEXT_PRIMARY);
        label.setFont(isBold ? FONT_LABEL : FONT_BODY_SMALL);
    }

    /**
     * Style a combo box.
     */
    public static void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(BG_SURFACE);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_BODY_SMALL);
        combo.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    /**
     * Style a scroll pane.
     */
    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.getViewport().setBackground(BG_SURFACE);
        scrollPane.setBackground(BG_SURFACE);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    /**
     * Style a table with alternating row colors.
     */
    public static void styleTable(JTable table) {
        table.setBackground(BG_SURFACE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY_SMALL);
        table.setRowHeight(36);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(FONT_LABEL);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER));
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : TABLE_ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(PRIMARY_LIGHT);
                    c.setForeground(TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, SPACE_SM, 0, SPACE_SM));
                return c;
            }
        });
    }

    // ==================== BUTTON METHODS ====================

    /**
     * Create a navigation button.
     */
    public static JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBackground(NAV_BG);
        btn.setForeground(TEXT_ON_PRIMARY);
        btn.setFont(FONT_BODY);
        btn.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Set navigation button as active.
     */
    public static void setNavButtonActive(JButton btn, boolean active) {
        if (active) {
            btn.setBackground(NAV_ACTIVE);
        } else {
            btn.setBackground(NAV_BG);
        }
    }

    /**
     * Create a primary button.
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(PRIMARY);
        btn.setForeground(TEXT_ON_PRIMARY);
        btn.setFont(FONT_BUTTON);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }

    /**
     * Create a secondary button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBackground(BG_SURFACE);
        btn.setForeground(PRIMARY);
        btn.setFont(FONT_BUTTON);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Create a danger button (for delete actions).
     */
    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(ERROR);
        btn.setForeground(TEXT_ON_PRIMARY);
        btn.setFont(FONT_BUTTON);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }

    /**
     * Create a ghost button (text only).
     */
    public static JButton createGhostButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setForeground(TEXT_SECONDARY);
        btn.setFont(FONT_BUTTON);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ==================== PANEL METHODS ====================

    /**
     * Create a stat card for the dashboard.
     */
    public static JPanel createStatCard(String title, String value, String subtitle) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(SPACE_SM, SPACE_SM));
        card.setBackground(BG_SURFACE);
        card.setBorder(createCardBorder());

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setForeground(TEXT_SECONDARY);
        titleLabel.setFont(FONT_CAPTION);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(PRIMARY);
        valueLabel.setFont(FONT_CARD_VALUE);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setForeground(TEXT_MUTED);
        subLabel.setFont(FONT_CAPTION);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLabel, BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        center.setOpaque(false);
        center.add(valueLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(subLabel, BorderLayout.WEST);

        card.add(top, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Create a card panel.
     */
    public static JPanel createCardContainer() {
        JPanel card = new JPanel();
        card.setBackground(BG_SURFACE);
        card.setBorder(createCardBorder());
        return card;
    }

    /**
     * Create a section title label.
     */
    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(FONT_SECTION);
        return label;
    }

    /**
     * Create a section subtitle label.
     */
    public static JLabel createSectionSubtitle(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_SECONDARY);
        label.setFont(FONT_BODY_SMALL);
        return label;
    }

    // ==================== BORDER METHODS ====================

    /**
     * Create a card border.
     */
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(SPACE_MD, SPACE_MD, SPACE_MD, SPACE_MD));
    }

    /**
     * Create a section border with title.
     */
    public static Border createSectionBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER),
                        title,
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        FONT_CAPTION,
                        TEXT_SECONDARY),
                BorderFactory.createEmptyBorder(SPACE_SM, SPACE_SM, SPACE_SM, SPACE_SM));
    }

    /**
     * Create panel padding border.
     */
    public static Border createPanelPadding() {
        return BorderFactory.createEmptyBorder(SPACE_LG, SPACE_LG, SPACE_LG, SPACE_LG);
    }

    // ==================== LAYOUT HELPERS ====================

    /**
     * Create a horizontal panel with components.
     */
    public static JPanel createHorizontalPanel(int gap, JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        panel.setOpaque(false);
        for (JComponent comp : components) {
            panel.add(comp);
        }
        return panel;
    }

    /**
     * Create GridBagConstraints for forms.
     */
    public static GridBagConstraints createFormGBC() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(SPACE_SM, SPACE_SM, SPACE_SM, SPACE_SM);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    /**
     * Add a form row with label and field.
     */
    public static void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
            String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        styleLabel(label, true);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }
}
