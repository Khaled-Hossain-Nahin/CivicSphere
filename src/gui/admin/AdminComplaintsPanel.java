package gui.admin;

import gui.common.AssignOfficerDialog;
import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernComboBox;
import gui.components.ModernTable;
import gui.components.ModernTextField;
import gui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Category;
import model.Complaint;
import model.ComplaintStatus;
import model.Officer;
import model.Role;
import model.User;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.UITheme;

public class AdminComplaintsPanel extends JPanel {
    private final ComplaintService complaintService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final Consumer<String> onViewComplaint;
    private final Runnable onDataChanged;

    private final RoundedPanel filterCard;
    private final RoundedPanel tableCard;

    private final ModernTextField searchField = new ModernTextField("Search by ID or location...");
    private final ModernComboBox<Object> statusFilter = new ModernComboBox<Object>();
    private final ModernComboBox<Object> categoryFilter = new ModernComboBox<Object>();
    private final ModernComboBox<Object> officerFilter = new ModernComboBox<Object>();

    private final DefaultTableModel tableModel;
    private final ModernTable table;
    private final List<Complaint> displayedList = new ArrayList<Complaint>();

    public AdminComplaintsPanel(ComplaintService complaintService, UserService userService,
                                CategoryService categoryService, Consumer<String> onViewComplaint,
                                Runnable onDataChanged) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.onViewComplaint = onViewComplaint;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.bgPrimary());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        filterCard = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10), 12);
        filterCard.setBackground(UITheme.cardBg());
        searchField.setPreferredSize(new Dimension(220, 38));
        searchField.addActionListener(e -> applyFilters());

        statusFilter.setPreferredSize(new Dimension(140, 38));
        statusFilter.addItem("All Statuses");
        for (ComplaintStatus s : ComplaintStatus.values()) {
            statusFilter.addItem(s);
        }

        categoryFilter.setPreferredSize(new Dimension(155, 38));
        officerFilter.setPreferredSize(new Dimension(165, 38));

        ModernButton filterBtn = new ModernButton("Filter", ModernButton.Variant.PRIMARY);
        filterBtn.addActionListener(e -> applyFilters());

        ModernButton clearBtn = new ModernButton("Clear", ModernButton.Variant.SECONDARY);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            categoryFilter.setSelectedIndex(0);
            officerFilter.setSelectedIndex(0);
            applyFilters();
        });

        ModernButton assignBtn = new ModernButton("Assign / Reassign Selected", ModernButton.Variant.SECONDARY);
        assignBtn.addActionListener(e -> assignSelected());

        filterCard.add(searchField);
        filterCard.add(statusFilter);
        filterCard.add(categoryFilter);
        filterCard.add(officerFilter);
        filterCard.add(filterBtn);
        filterCard.add(clearBtn);
        filterCard.add(assignBtn);
        add(filterCard, BorderLayout.NORTH);

        tableCard = new RoundedPanel(new BorderLayout(), 12);
        tableCard.setBackground(UITheme.cardBg());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"Complaint ID", "Citizen", "Category", "Location", "Assigned Officer", "Submitted", "Status", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return col == 7; }
        };

        table = new ModernTable(tableModel);
        table.setStatusColumn(6);
        table.setActionColumn(7, "Details", row -> {
            if (row >= 0 && row < displayedList.size()) {
                onViewComplaint.accept(displayedList.get(row).getId());
            }
        });

        tableCard.add(ModernTable.wrapInScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private void assignSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedList.size()) {
            Dialogs.showWarning(this, "No Selection", "Please select a complaint row from the table first.");
            return;
        }
        Complaint c = displayedList.get(row);
        if (c.getStatus() == ComplaintStatus.RESOLVED) {
            Dialogs.showWarning(this, "Already Resolved", "Resolved complaints cannot be reassigned.");
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        AssignOfficerDialog dlg = new AssignOfficerDialog(owner, c, complaintService, userService, categoryService);
        dlg.setVisible(true);
        if (dlg.isAssigned()) {
            onDataChanged.run();
        }
    }

    public void refreshData() {
        setBackground(UITheme.bgPrimary());
        filterCard.setBackground(UITheme.cardBg());
        tableCard.setBackground(UITheme.cardBg());

        Object prevCat = categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Categories");
        for (Category c : categoryService.getAllCategories()) {
            categoryFilter.addItem(c);
        }
        if (prevCat != null) categoryFilter.setSelectedItem(prevCat);

        Object prevOff = officerFilter.getSelectedItem();
        officerFilter.removeAllItems();
        officerFilter.addItem("All Officers");
        officerFilter.addItem("Unassigned");
        try {
            for (User u : userService.getUsersByRole(Role.OFFICER)) {
                officerFilter.addItem(u);
            }
        } catch (Exception ignored) {
        }
        if (prevOff != null) officerFilter.setSelectedItem(prevOff);

        applyFilters();
    }

    private void applyFilters() {
        try {
            List<Complaint> all = complaintService.getAllComplaints();
            ComplaintStatus status = statusFilter.getSelectedItem() instanceof ComplaintStatus
                    ? (ComplaintStatus) statusFilter.getSelectedItem() : null;
            String catId = categoryFilter.getSelectedItem() instanceof Category
                    ? ((Category) categoryFilter.getSelectedItem()).getId() : null;
            String officerId = null;
            Object offSel = officerFilter.getSelectedItem();
            if ("Unassigned".equals(offSel)) {
                officerId = "UNASSIGNED";
            } else if (offSel instanceof Officer) {
                officerId = ((Officer) offSel).getId();
            }

            List<Complaint> filtered = complaintService.filterComplaints(all, searchField.getText(), status, catId, officerId);
            displayedList.clear();
            displayedList.addAll(filtered);
            tableModel.setRowCount(0);

            for (Complaint c : displayedList) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        userService.getUserNameById(c.getCitizenId()),
                        categoryService.getCategoryNameById(c.getCategoryId()),
                        c.getLocation(),
                        c.getAssignedOfficerId() == null ? "Unassigned" : userService.getUserNameById(c.getAssignedOfficerId()),
                        UITheme.formatDate(c.getCreatedAt()),
                        c.getStatus(),
                        "Details"
                });
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Load Error", ex.getMessage());
        }
    }
}