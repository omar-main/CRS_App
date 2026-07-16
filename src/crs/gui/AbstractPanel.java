package crs.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Abstract base class for CRS GUI panels.
 * Provides shared utility methods for displaying messages and styling.
 * Demonstrates abstraction through abstract class with concrete helper methods.
 */
public abstract class AbstractPanel extends JPanel {

    /**
     * Initialize the panel with default CRS dark styling.
     */
    protected AbstractPanel() {
        UIStyle.applyDarkBackground(this);
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    }

    /**
     * Show an informational message dialog.
     * 
     * @param message The message to display
     * @param title   The dialog title
     */
    protected void showInfoMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show an error message dialog.
     * 
     * @param message The error message to display
     * @param title   The dialog title
     */
    protected void showErrorMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Show a warning message dialog.
     * 
     * @param message The warning message to display
     * @param title   The dialog title
     */
    protected void showWarningMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Show a confirmation dialog with Yes/No options.
     * 
     * @param message The confirmation message
     * @param title   The dialog title
     * @return true if user clicked Yes, false otherwise
     */
    protected boolean showConfirmDialog(String message, String title) {
        int result = JOptionPane.showConfirmDialog(this, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    /**
     * Create a standard header panel with title and subtitle.
     * 
     * @param titleText    The main title text
     * @param subtitleText The subtitle text
     * @return A configured header panel
     */
    protected JPanel createHeaderPanel(String titleText, String subtitleText) {
        JLabel title = UIStyle.createSectionTitle(titleText);
        JLabel subtitle = UIStyle.createSectionSubtitle(subtitleText);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        return header;
    }

    /**
     * Create a styled label with primary text color.
     * 
     * @param text The label text
     * @return A styled label
     */
    protected JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UIStyle.TEXT_PRIMARY);
        return label;
    }

    /**
     * Apply read-only styling to a text field.
     * 
     * @param field The text field to style
     */
    protected void makeReadOnly(JTextField field) {
        field.setEditable(false);
        field.setBackground(UIStyle.BG_PANEL);
    }

    /**
     * Called to refresh the panel's data from its services.
     * Subclasses should override to implement refresh behavior.
     */
    protected void refreshData() {
        // Default: no-op, subclasses override as needed
    }
}
