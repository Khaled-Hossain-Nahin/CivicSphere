package gui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import util.UITheme;

public class SidebarNavItem extends JButton {
    public enum IconType {
        DASHBOARD, REPORT, LIST, HISTORY, USERS, CATEGORIES, LOGOUT
    }

    private final IconType iconType;
    private boolean active = false;
    private boolean hovered = false;

    public SidebarNavItem(String text, IconType iconType) {
        super(text);
        this.iconType = iconType;
        setFont(UITheme.FONT_BODY_BOLD);
        setForeground(UITheme.textMutedDark());
        setHorizontalAlignment(SwingConstants.LEFT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(0, 46, 0, 16));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        setPreferredSize(new Dimension(220, 44));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setForeground(active ? UITheme.textOnDark() : UITheme.textMutedDark());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (active) {
            g2.setColor(UITheme.bgSidebarActive());
            g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 8, 8);
            g2.setColor(UITheme.neonHighlight());
            g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
        } else if (hovered) {
            g2.setColor(UITheme.bgSidebarHover());
            g2.fillRoundRect(10, 2, getWidth() - 20, getHeight() - 4, 8, 8);
        }

        Color iconColor = active
                ? UITheme.neonHighlight()
                : (iconType == IconType.LOGOUT ? UITheme.error() : UITheme.textMutedDark());
        drawIcon(g2, iconColor, 20, (getHeight() - 16) / 2);

        g2.dispose();
        setForeground(active ? UITheme.textOnDark()
                : (iconType == IconType.LOGOUT ? UITheme.error() : UITheme.textMutedDark()));
        super.paintComponent(g);
    }

    private void drawIcon(Graphics2D g2, Color color, int x, int y) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (iconType) {
            case DASHBOARD:
                g2.drawRoundRect(x, y, 6, 6, 2, 2);
                g2.drawRoundRect(x + 9, y, 6, 6, 2, 2);
                g2.drawRoundRect(x, y + 9, 6, 6, 2, 2);
                g2.drawRoundRect(x + 9, y + 9, 6, 6, 2, 2);
                break;
            case REPORT:
                g2.drawOval(x, y, 15, 15);
                g2.drawLine(x + 7, y + 4, x + 7, y + 11);
                g2.drawLine(x + 4, y + 7, x + 11, y + 7);
                break;
            case LIST:
                g2.drawLine(x, y + 3, x + 15, y + 3);
                g2.drawLine(x, y + 8, x + 15, y + 8);
                g2.drawLine(x, y + 13, x + 11, y + 13);
                break;
            case HISTORY:
                g2.drawOval(x, y, 15, 15);
                g2.drawLine(x + 7, y + 4, x + 7, y + 8);
                g2.drawLine(x + 7, y + 8, x + 11, y + 10);
                break;
            case USERS:
                g2.drawOval(x + 4, y + 1, 7, 7);
                g2.drawArc(x, y + 9, 15, 10, 0, 180);
                break;
            case CATEGORIES:
                g2.drawRoundRect(x + 1, y + 2, 13, 11, 3, 3);
                g2.drawLine(x + 1, y + 6, x + 14, y + 6);
                break;
            case LOGOUT:
                g2.drawLine(x + 6, y + 1, x + 1, y + 1);
                g2.drawLine(x + 1, y + 1, x + 1, y + 14);
                g2.drawLine(x + 1, y + 14, x + 6, y + 14);
                g2.drawLine(x + 6, y + 7, x + 14, y + 7);
                g2.drawLine(x + 11, y + 4, x + 14, y + 7);
                g2.drawLine(x + 11, y + 10, x + 14, y + 7);
                break;
        }
    }
}
