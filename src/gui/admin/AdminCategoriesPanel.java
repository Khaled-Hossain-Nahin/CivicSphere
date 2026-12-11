package gui.admin;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernTable;
import gui.components.ModernTextField;
import gui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Category;
import service.CategoryService;
import util.UITheme;

public class AdminCategoriesPanel extends JPanel {
    private final CategoryService categoryService;
    private final Runnable onDataChanged;
    private final Runnable themeListener = this::refreshTheme;

    private final DefaultTableModel tableModel;
    private final ModernTable table;
    private final List<Category> categoryList = new ArrayList<Category>();

    private final JLabel titleLabel;

    public AdminCategoriesPanel(CategoryService categoryService, Runnable onDataChanged) {
        this.categoryService = categoryService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        RoundedPanel toolbar = new RoundedPanel(new BorderLayout(), 12);
        toolbar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        titleLabel = new JLabel("Complaint Categories");
        titleLabel.setFont(UITheme.FONT_SUBTITLE);
        toolbar.add(titleLabel, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        ModernButton editBtn = new ModernButton("Edit Selected", ModernButton.Variant.SECONDARY);
        editBtn.addActionListener(e -> handleEditSelected());

        ModernButton toggleBtn = new ModernButton("Activate / Deactivate", ModernButton.Variant.SECONDARY);
        toggleBtn.addActionListener(e -> handleToggleActive());

        ModernButton addBtn = new ModernButton("+ Add Category", ModernButton.Variant.PRIMARY);
        addBtn.addActionListener(e -> openCategoryDialog(null));

        btns.add(editBtn);
        btns.add(toggleBtn);
        btns.add(addBtn);
        toolbar.add(btns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(), 12);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"Category ID", "Category Name", "Description", "Status", "Created"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new ModernTable(tableModel);
        table.setActiveBadgeColumn(3);

        card.add(ModernTable.wrapInScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refreshTheme();
        UITheme.addThemeListener(themeListener);
    }

    public void refreshTheme() {
        setBackground(UITheme.bg());
        if (titleLabel != null) {
            titleLabel.setForeground(UITheme.textPrimary());
        }
        revalidate();
        repaint();
    }

    private Category getSelectedCategory() {
        int r = table.getSelectedRow();
        return (r >= 0 && r < categoryList.size()) ? categoryList.get(r) : null;
    }

    private void handleEditSelected() {
        Category selected = getSelectedCategory();
        if (selected == null) {
            Dialogs.showWarning(this, "No Selection", "Please select a category to edit.");
            return;
        }
        openCategoryDialog(selected);
    }

    private void handleToggleActive() {
        Category selected = getSelectedCategory();
        if (selected == null) {
            Dialogs.showWarning(this, "No Selection", "Please select a category first.");
            return;
        }
        boolean next = !selected.isActive();
        String action = next ? "activate" : "deactivate";
        if (!Dialogs.confirm(this, "Confirm Category Update",
                "Are you sure you want to " + action + " category '" + selected.getName()
                        + "'? Deactivated categories remain visible in existing complaint history.")) {
            return;
        }
        try {
            categoryService.setCategoryActive(selected.getId(), next);
            Dialogs.showSuccess(this, "Category Updated", "Category status updated.");
            onDataChanged.run();
        } catch (Exception ex) {
            Dialogs.showError(this, "Error", ex.getMessage());
        }
    }

    private void openCategoryDialog(final Category existing) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, existing == null ? "Add New Category" : "Edit Category", true);
        dlg.setSize(440, 310);
        dlg.setLocationRelativeTo(owner);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.card());
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        ModernTextField nameField = new ModernTextField("e.g., Public Parks");
        ModernTextField descField = new ModernTextField("Short description of problems in this category");
        if (existing != null) {
            nameField.setText(existing.getName());
            descField.setText(existing.getDescription());
        }

        int row = 0;
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0);
        JLabel nLbl = new JLabel("Category Name *");
        nLbl.setFont(UITheme.FONT_BOLD);
        nLbl.setForeground(UITheme.textPrimary());
        form.add(nLbl, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 12, 0);
        form.add(nameField, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0);
        JLabel dLbl = new JLabel("Description");
        dLbl.setFont(UITheme.FONT_BOLD);
        dLbl.setForeground(UITheme.textPrimary());
        form.add(dLbl, gbc);

        gbc.gridy = row; gbc.insets = new Insets(0, 0, 8, 0);
        form.add(descField, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancel.addActionListener(e -> dlg.dispose());
        ModernButton save = new ModernButton(existing == null ? "Add Category" : "Save Changes", ModernButton.Variant.PRIMARY);
        save.addActionListener(e -> {
            try {
                if (existing == null) {
                    categoryService.addCategory(nameField.getText(), descField.getText());
                    Dialogs.showSuccess(dlg, "Category Added", "New category created successfully.");
                } else {
                    categoryService.updateCategory(existing.getId(), nameField.getText(), descField.getText());
                    Dialogs.showSuccess(dlg, "Category Updated", "Category changes saved.");
                }
                dlg.dispose();
                onDataChanged.run();
            } catch (Exception ex) {
                Dialogs.showError(dlg, "Validation Error", ex.getMessage());
            }
        });
        actions.add(cancel);
        actions.add(save);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    public void refreshData() {
        categoryList.clear();
        categoryList.addAll(categoryService.getAllCategories());
        tableModel.setRowCount(0);
        for (Category c : categoryList) {
            tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getDescription(), c.isActive(), UITheme.formatDate(c.getCreatedAt())
            });
        }
    }
}
