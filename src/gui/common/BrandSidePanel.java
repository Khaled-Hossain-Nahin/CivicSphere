package gui.common;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import util.UITheme;

public class BrandSidePanel extends JPanel {
    public BrandSidePanel() {
        setPreferredSize(new Dimension(420, 620));
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_SIDEBAR, w, h, Color.decode("#0D1B2E"));
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(22, 166, 161, 24));
        g2.fillOval(-60, h - 220, 280, 280);
        g2.fillOval(w - 140, -60, 220, 220);

        int ex = 44;
        int ey = 64;
        g2.setColor(UITheme.ACCENT);
        g2.fillRoundRect(ex, ey, 48, 48, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(ex + 13, ey + 24, ex + 21, ey + 32);
        g2.drawLine(ex + 21, ey + 32, ex + 35, ey + 16);

        g2.setColor(UITheme.TEXT_ON_DARK);
        g2.setFont(new Font(UITheme.FONT_BRAND.getFamily(), Font.BOLD, 30));
        g2.drawString("CivicSphere", ex, ey + 96);

        g2.setColor(UITheme.ACCENT);
        g2.setFont(UITheme.FONT_BODY_BOLD);
        g2.drawString("Smart Community Reporting System", ex, ey + 122);

        g2.setColor(UITheme.TEXT_MUTED_DARK);
        g2.setFont(UITheme.FONT_BODY);
        drawWrappedLine(g2, "Report local infrastructure problems, coordinate field officers, and monitor every resolution step transparently.", ex, ey + 164, w - 88, 22);

        String[] highlights = {
                "Submit & track community issues in real time",
                "Structured officer assignment & field updates",
                "Complete audit timeline for every complaint",
                "Offline-ready local desktop persistence"
        };
        int fy = ey + 260;
        for (String item : highlights) {
            g2.setColor(UITheme.ACCENT);
            g2.fillOval(ex, fy - 9, 8, 8);
            g2.setColor(UITheme.TEXT_ON_DARK);
            g2.setFont(UITheme.FONT_BODY);
            g2.drawString(item, ex + 18, fy);
            fy += 34;
        }
        
        g2.setColor(UITheme.TEXT_MUTED_DARK);
        g2.setFont(UITheme.FONT_SMALL);
        g2.drawString("CivicSphere Desktop Platform  -  v1.0", ex, h - 32);
        g2.dispose();
    }

    private void drawWrappedLine(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int currY = y;
        for (String word : words) {
            String test = line.length() == 0 ? word : line.toString() + " " + word;
            if (g2.getFontMetrics().stringWidth(test) > maxWidth) {
                g2.drawString(line.toString(), x, currY);
                line = new StringBuilder(word);
                currY += lineHeight;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, currY);
        }
    }
}
