package gui.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import util.UITheme;

public class ModernComboBox<E> extends JComboBox<E> {

    public ModernComboBox() {
        super();
        init();
    }

    public ModernComboBox(E[] items) {
        super(items);
        init();
    }

    private void init() {
        setFont(UITheme.FONT_BODY);
        setOpaque(false);
        setFocusable(false);
        setUI(new ModernComboBoxUI());
        setRenderer(new ModernComboRenderer());
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 28));
    }

    private Color currentBorderColor() {
        return UITheme.isDark() ? Color.decode("#263A55") : Color.decode("#CBD5E1");
    }

    private Color currentSelectColor() {
        return UITheme.isDark() ? Color.decode("#192D4D") : Color.decode("#EBF0FF");
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 160), Math.max(d.height, 38));
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension d = super.getMinimumSize();
        return new Dimension(Math.max(d.width, 120), 38);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(UITheme.cardBg());
        g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);

        g2.setColor(currentBorderColor());
        g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);

        // Draw selected value directly so text is always crisp in Light and Dark mode
        Object selected = getSelectedItem();
        if (selected != null) {
            g2.setFont(getFont());
            g2.setColor(UITheme.textPrimary());
            FontMetrics fm = g2.getFontMetrics();
            String text = selected.toString();
            int maxTextWidth = Math.max(20, w - 42);
            if (fm.stringWidth(text) > maxTextWidth) {
                while (text.length() > 1 && fm.stringWidth(text + "...") > maxTextWidth) {
                    text = text.substring(0, text.length() - 1);
                }
                text = text + "...";
            }
            int textY = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, 12, textY);
        }

        g2.dispose();
        paintChildren(g);
    }

    private class ModernComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setFont(UITheme.FONT_BODY);
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            setOpaque(true);
            if (isSelected) {
                setBackground(currentSelectColor());
                setForeground(UITheme.textPrimary());
            } else {
                setBackground(UITheme.cardBg());
                setForeground(UITheme.textPrimary());
            }
            return this;
        }
    }

    private class ModernComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.setColor(UITheme.textSecondary());
                    Polygon arrow = new Polygon(
                            new int[]{cx - 4, cx + 4, cx},
                            new int[]{cy - 2, cy - 2, cy + 3},
                            3
                    );
                    g2.fillPolygon(arrow);
                    g2.dispose();
                }
            };
            btn.setBorder(BorderFactory.createEmptyBorder());
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setOpaque(false);
            btn.setPreferredSize(new Dimension(24, 24));
            return btn;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // Handled cleanly in ModernComboBox.paintComponent
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            // Handled cleanly in ModernComboBox.paintComponent
        }

        @Override
        protected ComboPopup createPopup() {
            return new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(currentBorderColor(), 1));
                }

                @Override
                public void show() {
                    setBorder(BorderFactory.createLineBorder(currentBorderColor(), 1));
                    list.setBackground(UITheme.cardBg());
                    list.setForeground(UITheme.textPrimary());
                    list.setSelectionBackground(currentSelectColor());
                    list.setSelectionForeground(UITheme.textPrimary());
                    super.show();
                }
            };
        }

        @Override
        protected Insets getInsets() {
            return new Insets(0, 0, 0, 0);
        }
    }
}