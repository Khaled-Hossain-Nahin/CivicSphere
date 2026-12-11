package gui.components;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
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
import javax.swing.ListCellRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import util.UITheme;

public class ModernComboBox<E> extends JComboBox<E> {

    private final Runnable themeListener = this::applyTheme;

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
        applyTheme();
        UITheme.addThemeListener(themeListener);
    }

    public void applyTheme() {
        setBackground(UITheme.inputBg());
        setForeground(UITheme.textPrimary());
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.border(), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 6)
        ));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UITheme.inputBg());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
        g2.dispose();
        super.paintComponent(g);
    }

    private class ModernComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setFont(UITheme.FONT_BODY);
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

            if (index == -1) {
                // Selected item shown inside the closed combo box
                setOpaque(false);
                setBackground(UITheme.inputBg());
                setForeground(UITheme.textPrimary());
            } else {
                // Items inside the open dropdown popup
                setOpaque(true);
                if (isSelected) {
                    setBackground(UITheme.rowSelect());
                    setForeground(UITheme.textPrimary());
                } else {
                    setBackground(UITheme.card());
                    setForeground(UITheme.textPrimary());
                }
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
                    int w = getWidth();
                    int h = getHeight();
                    int cx = w / 2;
                    int cy = h / 2;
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
            g.setColor(UITheme.inputBg());
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            ListCellRenderer<Object> renderer = comboBox.getRenderer();
            Component c = renderer.getListCellRendererComponent(
                    listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            c.setForeground(UITheme.textPrimary());
            c.setBackground(UITheme.inputBg());
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, false);
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(UITheme.border(), 1));
                }

                @Override
                protected void configureList() {
                    super.configureList();
                    list.setBackground(UITheme.card());
                    list.setForeground(UITheme.textPrimary());
                    list.setSelectionBackground(UITheme.rowSelect());
                    list.setSelectionForeground(UITheme.textPrimary());
                }

                @Override
                public void show() {
                    setBorder(BorderFactory.createLineBorder(UITheme.border(), 1));
                    list.setBackground(UITheme.card());
                    list.setForeground(UITheme.textPrimary());
                    list.setSelectionBackground(UITheme.rowSelect());
                    list.setSelectionForeground(UITheme.textPrimary());
                    super.show();
                }
            };
            return popup;
        }

        @Override
        protected Insets getInsets() {
            return new Insets(0, 0, 0, 0);
        }
    }
}
