package relieflink.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.Insets;

/**
 * Custom JTextField with placeholder text rendering.
 * Used for formatted number and text inputs in dialogs.
 */
public class NumericField extends JTextField {
    private String placeholder = "";

    public void setPlaceholder(String text) {
        this.placeholder = text;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !placeholder.isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setFont(getFont());
            g2.setColor(new Color(0, 0, 0, 95));
            Insets in = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, in.left, getHeight() / 2 + (fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
