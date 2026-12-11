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

        Color startBg = UITheme.isDark() ? UITheme.bgPrimary() : UITheme.primary();
        Color endBg = UITheme.isDark() ? UITheme.cardBg() : UITheme.primaryHover();
        GradientPaint gp = new GradientPaint(0, 0, startBg, w, h, endBg);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);

        Color glowColor = UITheme.isDark()
                ? new Color(0, 217, 255, 22)
                : new Color(255, 255, 255, 24);
        g2.setColor(glowColor);
        g2.fillOval(-60, h - 220, 280, 280);
        g2.fillOval(w - 140, -60, 220, 220);

        int ex = 44;
        int ey = 64;
        Color badgeBg = UITheme.isDark() ? UITheme.primary() : Color.WHITE;
        Color checkColor = UITheme.isDark() ? Color.WHITE : UITheme.primary();
        g2.setColor(badgeBg);
        g2.fillRoundRect(ex, ey, 48, 48, 12, 12);
        g2.setColor(checkColor);
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(ex + 13, ey + 24, ex + 21, ey + 32);
        g2.drawLine(ex + 21, ey + 32, ex + 35, ey + 16);

        Color titleColor = UITheme.isDark() ? UITheme.textPrimary() : Color.WHITE;
        Color subColor = UITheme.isDark() ? UITheme.neonHighlight() : new Color(219, 234, 254);
        Color bodyColor = UITheme.isDark() ? UITheme.textSecondary() : new Color(226, 232, 240);
        Color listTextColor = UITheme.isDark() ? UITheme.textPrimary() : Color.WHITE;
        Color dotColor = UITheme.isDark() ? UITheme.neonHighlight() : Color.WHITE;

        g2.setColor(titleColor);
        g2.setFont(new Font(UITheme.FONT_BRAND.getFamily(), Font.BOLD, 30));
        g2.drawString("CivicSphere", ex, ey + 96);

        g2.setColor(subColor);
        g2.setFont(UITheme.FONT_BODY_BOLD);
        g2.drawString("Smart Community Reporting System", ex, ey + 122);

        g2.setColor(bodyColor);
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
            g2.setColor(dotColor);
            g2.fillOval(ex, fy - 9, 8, 8);
            g2.setColor(listTextColor);
            g2.setFont(UITheme.FONT_BODY);
            g2.drawString(item, ex + 18, fy);
            fy += 34;
        }

        g2.setColor(bodyColor);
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