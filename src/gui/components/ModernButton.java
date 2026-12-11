package gui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import util.UITheme;

public class ModernButton extends JButton {
    public enum Variant {
        PRIMARY, SECONDARY, DANGER, SUCCESS, GHOST
    }

    private Variant variant;
    private boolean hovered = false;
    private boolean pressed = false;
    private int cornerRadius = 8;

    public ModernButton(String text) {
        this(text, Variant.PRIMARY);
    }

    public ModernButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(UITheme.FONT_BUTTON);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(9, 18, 9, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setVariant(Variant variant) {
        this.variant = variant;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 96), Math.max(d.height, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg;
        Color fg;
        Color border = null;

        if (!isEnabled()) {
            bg = UITheme.isDark() ? Color.decode("#18263B") : Color.decode("#E2E8F0");
            fg = UITheme.textSecondary();
        } else {
            switch (variant) {
                case PRIMARY:
                    bg = pressed ? UITheme.primaryHover().darker() : (hovered ? UITheme.primaryHover() : UITheme.primary());
                    fg = Color.WHITE;
                    break;
                case DANGER:
                    bg = pressed ? UITheme.error().darker() : (hovered ? UITheme.error().brighter() : UITheme.error());
                    fg = Color.WHITE;
                    break;
                case SUCCESS:
                    bg = pressed ? UITheme.success().darker() : (hovered ? UITheme.success().brighter() : UITheme.success());
                    fg = Color.WHITE;
                    break;
                case SECONDARY:
                    bg = pressed ? UITheme.rowSelect() : (hovered ? UITheme.rowAlt() : UITheme.cardBg());
                    fg = UITheme.textPrimary();
                    border = UITheme.border();
                    break;
                case GHOST:
                    bg = pressed ? UITheme.rowSelect() : (hovered ? UITheme.rowAlt() : new Color(0, 0, 0, 0));
                    fg = UITheme.isDark() ? UITheme.neonHighlight() : UITheme.primary();
                    break;
                default:
                    bg = UITheme.primary();
                    fg = Color.WHITE;
                    break;
            }
        }

        if (bg.getAlpha() > 0) {
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        }
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        }

        setForeground(fg);
        g2.dispose();
        super.paintComponent(g);
    }
}
