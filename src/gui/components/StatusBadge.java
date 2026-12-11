package gui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import model.ComplaintStatus;
import util.UITheme;

public class StatusBadge extends JLabel {
    private Color pillBg;
    private Color pillFg;

    public StatusBadge(ComplaintStatus status) {
        setStatus(status);
        init();
    }

    public StatusBadge(String text, Color fg, Color bg) {
        setText(text);
        this.pillFg = fg;
        this.pillBg = bg;
        init();
    }

    private void init() {
        setFont(UITheme.FONT_BADGE);
        setOpaque(false);
        setHorizontalAlignment(CENTER);
    }

    public void setStatus(ComplaintStatus status) {
        setText(status == null ? "Unknown" : status.getDisplayName());
        this.pillFg = UITheme.statusForeground(status);
        this.pillBg = UITheme.statusBackground(status);
        setForeground(this.pillFg);
        repaint();
    }

    public static StatusBadge activeBadge(boolean active) {
        return active
                ? new StatusBadge("Active", UITheme.success(), UITheme.successBg())
                : new StatusBadge("Inactive", UITheme.error(), UITheme.errorBg());
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(getText() == null ? "" : getText()) + 22;
        return new Dimension(Math.max(w, 78), 24);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pillBg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g2.dispose();
        setForeground(pillFg);
        super.paintComponent(g);
    }
}
