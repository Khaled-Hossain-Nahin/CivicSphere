package gui.components;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import util.UITheme;

public class ModernPasswordField extends JPasswordField {
    private String placeholder = "";
    private boolean focused = false;
    private final char defaultEchoChar;

    public ModernPasswordField(String placeholder) {
        this.placeholder = placeholder;
        this.defaultEchoChar = getEchoChar();
        setFont(UITheme.FONT_BODY);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        refreshTheme();

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
    }

    public void refreshTheme() {
        setForeground(UITheme.textPrimary());
        setCaretColor(UITheme.textPrimary());
        setBackground(UITheme.cardBg());
        repaint();
    }

    public void setPasswordVisible(boolean visible) {
        setEchoChar(visible ? (char) 0 : defaultEchoChar);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 40));
    }

    @Override
    protected void paintComponent(Graphics g) {
        setForeground(UITheme.textPrimary());
        setCaretColor(UITheme.textPrimary());

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? UITheme.cardBg() : UITheme.bgPrimary());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

        g2.setColor(focused ? UITheme.neonHighlight() : UITheme.border());
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        g2.dispose();

        super.paintComponent(g);

        if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
            Graphics2D gp = (Graphics2D) g.create();
            gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gp.setColor(UITheme.textSecondary());
            gp.setFont(getFont());
            int y = (getHeight() + gp.getFontMetrics().getAscent() - gp.getFontMetrics().getDescent()) / 2;
            gp.drawString(placeholder, 12, y);
            gp.dispose();
        }
    }
}
