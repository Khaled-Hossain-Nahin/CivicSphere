package gui.components;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.function.IntConsumer;
import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import model.ComplaintStatus;
import util.UITheme;

public class ModernTable extends JTable {
    public ModernTable(DefaultTableModel model) {
        super(model);
        setFont(UITheme.FONT_BODY);
        setForeground(UITheme.textPrimary());
        setBackground(UITheme.cardBg());
        setRowHeight(44);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(UITheme.border());
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(UITheme.rowSelect());
        setSelectionForeground(UITheme.textPrimary());
        setFillsViewportHeight(true);

        JTableHeader header = getTableHeader();
        header.setFont(UITheme.FONT_TABLE_HEADER);
        header.setBackground(UITheme.bgPrimary());
        header.setForeground(UITheme.textSecondary());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());

        setDefaultRenderer(Object.class, new StripedCellRenderer());
    }

    public static JScrollPane wrapInScrollPane(ModernTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.border(), 1));
        scroll.getViewport().setBackground(UITheme.cardBg());
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        return scroll;
    }

    public void setStatusColumn(int columnIndex) {
        getColumnModel().getColumn(columnIndex).setCellRenderer(new StatusBadgeRenderer());
    }

    public void setActiveBadgeColumn(int columnIndex) {
        getColumnModel().getColumn(columnIndex).setCellRenderer(new ActiveBadgeRenderer());
    }

    public void setActionColumn(int columnIndex, String buttonLabel, IntConsumer onRowAction) {
        ActionButtonCell cell = new ActionButtonCell(buttonLabel, onRowAction);
        getColumnModel().getColumn(columnIndex).setCellRenderer(cell);
        getColumnModel().getColumn(columnIndex).setCellEditor(cell);
        getColumnModel().getColumn(columnIndex).setMinWidth(105);
        getColumnModel().getColumn(columnIndex).setMaxWidth(130);
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setFont(UITheme.FONT_TABLE_HEADER);
            lbl.setForeground(UITheme.textSecondary());
            lbl.setBackground(UITheme.bgPrimary());
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.border()),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
            ));
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            return lbl;
        }
    }

    private static class StripedCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.textPrimary());
            if (!isSelected) {
                lbl.setBackground(row % 2 == 0 ? UITheme.cardBg() : UITheme.rowAlt());
            } else {
                lbl.setBackground(UITheme.rowSelect());
            }
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return lbl;
        }
    }

    private static class StatusBadgeRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? UITheme.rowSelect() : (row % 2 == 0 ? UITheme.cardBg() : UITheme.rowAlt()));
            if (value instanceof ComplaintStatus) {
                panel.add(new StatusBadge((ComplaintStatus) value));
            } else if (value != null) {
                panel.add(new StatusBadge(value.toString(), UITheme.textSecondary(), UITheme.bgPrimary()));
            }
            return panel;
        }
    }

    private static class ActiveBadgeRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? UITheme.rowSelect() : (row % 2 == 0 ? UITheme.cardBg() : UITheme.rowAlt()));
            boolean active = Boolean.TRUE.equals(value) || "Active".equalsIgnoreCase(String.valueOf(value));
            panel.add(StatusBadge.activeBadge(active));
            return panel;
        }
    }

    private static class ActionButtonCell extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
        private final String label;
        private final IntConsumer onRowAction;
        private int currentRow;

        ActionButtonCell(String label, IntConsumer onRowAction) {
            this.label = label;
            this.onRowAction = onRowAction;
        }

        private JPanel createCellPanel(JTable table, boolean isSelected, int row, boolean interactive) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? UITheme.rowSelect() : (row % 2 == 0 ? UITheme.cardBg() : UITheme.rowAlt()));

            ModernButton btn = new ModernButton(label, ModernButton.Variant.SECONDARY);
            btn.setFont(UITheme.FONT_BADGE);
            btn.setPreferredSize(new Dimension(88, 30));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (interactive) {
                btn.addActionListener((ActionEvent e) -> {
                    int modelRow = table.convertRowIndexToModel(currentRow);
                    fireEditingStopped();
                    onRowAction.accept(modelRow);
                });
            }
            panel.add(btn);
            return panel;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            return createCellPanel(table, isSelected, row, false);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            this.currentRow = row;
            return createCellPanel(table, true, row, true);
        }

        @Override
        public Object getCellEditorValue() {
            return label;
        }
    }
}
