package gui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.UITheme;

public class SimpleBarChart extends RoundedPanel {
    private final String title;
    private final LinkedHashMap<String, Integer> data = new LinkedHashMap<String, Integer>();
    private final List<Color> palette = new ArrayList<Color>();

    public SimpleBarChart(String title) {
        super(null, 12);
        this.title = title;
        palette.add(UITheme.primary());
        palette.add(UITheme.neonHighlight());
        palette.add(UITheme.warning());
        palette.add(UITheme.success());
        palette.add(Color.decode("#7C3AED"));
        palette.add(Color.decode("#EC4899"));
        palette.add(UITheme.textSecondary());
        setPreferredSize(new Dimension(380, 250));
    }

    public void setData(Map<String, Integer> entries) {
        data.clear();
        if (entries != null) {
            data.putAll(entries);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        setBackground(UITheme.cardBg());
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int padX = 20;
        int y = 28;
        g2.setFont(UITheme.FONT_SECTION_TITLE);
        g2.setColor(UITheme.textPrimary());
        g2.drawString(title, padX, y);

        if (data.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.textSecondary());
            g2.drawString("No data recorded yet.", padX, y + 36);
            g2.dispose();
            return;
        }

        int maxVal = 1;
        for (int v : data.values()) {
            if (v > maxVal) {
                maxVal = v;
            }
        }

        int labelWidth = 128;
        int countWidth = 40;
        int barAreaWidth = Math.max(80, getWidth() - padX * 2 - labelWidth - countWidth);
        int rowHeight = Math.min(30, Math.max(20, (getHeight() - 56) / Math.max(1, data.size())));
        int startY = 48;

        g2.setFont(UITheme.FONT_SMALL);
        FontMetrics fm = g2.getFontMetrics();
        int idx = 0;

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int rowY = startY + idx * rowHeight;
            String label = entry.getKey();
            if (fm.stringWidth(label) > labelWidth - 8) {
                while (label.length() > 3 && fm.stringWidth(label + "...") > labelWidth - 8) {
                    label = label.substring(0, label.length() - 1);
                }
                label = label + "...";
            }

            g2.setColor(UITheme.textSecondary());
            g2.drawString(label, padX, rowY + 14);

            int barX = padX + labelWidth;
            int barH = Math.min(14, rowHeight - 8);
            int barY = rowY + 3;

            g2.setColor(UITheme.bgPrimary());
            g2.fillRoundRect(barX, barY, barAreaWidth, barH, 6, 6);

            int value = entry.getValue();
            if (value > 0) {
                int fillW = Math.max(8, (int) Math.round((value * 1.0 / maxVal) * barAreaWidth));
                Color c = palette.get(idx % palette.size());
                g2.setColor(c);
                g2.fillRoundRect(barX, barY, fillW, barH, 6, 6);
            }

            g2.setColor(UITheme.textPrimary());
            g2.setFont(UITheme.FONT_LABEL);
            g2.drawString(String.valueOf(value), barX + barAreaWidth + 10, rowY + 14);
            g2.setFont(UITheme.FONT_SMALL);
            idx++;
        }

        g2.dispose();
    }
}
