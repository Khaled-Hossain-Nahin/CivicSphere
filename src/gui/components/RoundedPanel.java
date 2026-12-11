package gui.components;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import util.UITheme;

public class RoundedPanel extends JPanel {
    private int cornerRadius = 12;
    private Color borderColor = null;
    private boolean drawBorder = true;

    public RoundedPanel() {
        super();
        init();
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        init();
    }

    public RoundedPanel(LayoutManager layout, int cornerRadius) {
        super(layout);
        this.cornerRadius = cornerRadius;
        init();
    }

    private void init() {
        setOpaque(false);
        setBackground(UITheme.cardBg());
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setDrawBorder(boolean drawBorder) {
        this.drawBorder = drawBorder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        Color fill = getBackground() != null ? getBackground() : UITheme.cardBg();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);

        if (drawBorder) {
            Color stroke = borderColor != null ? borderColor : UITheme.border();
            g2.setColor(stroke);
            g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
