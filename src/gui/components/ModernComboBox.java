package gui.components;

import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import util.UITheme;

public class ModernComboBox<T> extends JComboBox<T> {
    public ModernComboBox() {
        super();
        style();
    }

    public ModernComboBox(T[] items) {
        super(items);
        style();
    }

    private void style() {
        setFont(UITheme.FONT_BODY);
        setBackground(UITheme.cardBg());
        setForeground(UITheme.textPrimary());
        setBorder(BorderFactory.createLineBorder(UITheme.border(), 1, true));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 140), Math.max(d.height, 40));
    }
}
