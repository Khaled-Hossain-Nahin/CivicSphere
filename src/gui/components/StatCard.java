package gui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import util.UITheme;

public class StatCard extends RoundedPanel {
    private final JLabel valueLabel;
    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final Color accentColor;

    public StatCard(String title, String initialValue, String subtitle, Color accentColor) {
        super(new BorderLayout(), 12);
        this.accentColor = accentColor;
        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        setPreferredSize(new Dimension(180, 134));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_LABEL.deriveFont(Font.BOLD, 15f));
        titleLabel.setForeground(UITheme.textSecondary());

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(UITheme.FONT_STAT_VALUE.deriveFont(Font.BOLD, 34f));
        valueLabel.setForeground(UITheme.textPrimary());

        subtitleLabel = new JLabel(subtitle == null ? "" : subtitle);
        subtitleLabel.setFont(UITheme.FONT_SMALL.deriveFont(Font.PLAIN, 13f));
        subtitleLabel.setForeground(UITheme.textSecondary());

        content.add(titleLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(valueLabel);
        if (subtitle != null && !subtitle.isEmpty()) {
            content.add(Box.createVerticalStrut(4));
            content.add(subtitleLabel);
        }

        add(content, BorderLayout.CENTER);
    }

    public void setValue(int value) {
        valueLabel.setText(String.valueOf(value));
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    @Override
    protected void paintComponent(Graphics g) {
        setBackground(UITheme.cardBg());
        titleLabel.setForeground(UITheme.textSecondary());
        valueLabel.setForeground(UITheme.textPrimary());
        subtitleLabel.setForeground(UITheme.textSecondary());

        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(accentColor);
        g2.fillRoundRect(0, 14, 4, getHeight() - 28, 4, 4);
        g2.dispose();
    }
}
