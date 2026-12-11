package gui.officer;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernComboBox;
import gui.components.ModernTable;
import gui.components.ModernTextField;
import gui.components.RoundedPanel;
import gui.components.StatCard;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Category;
import model.Complaint;
import model.ComplaintStatus;
import service.CategoryService;
import service.ComplaintService;
import util.UITheme;

public class OfficerDashboardPanel extends JPanel {
    private final ComplaintService complaintService;
    private final CategoryService categoryService;
    private final Consumer<String> onViewComplaint;
    private final boolean historyOnly;

    private final StatCard totalCard = new StatCard("Total Assigned", "0", "All assigned cases", UITheme.info());
    private final StatCard pendingCard = new StatCard("Needs Attention", "0", "Newly assigned work", UITheme.warning());
    private final StatCard progressCard = new StatCard("In Progress", "0", "Active field work", UITheme.neonHighlight());
    private final StatCard resolvedCard = new StatCard("Resolved", "0", "Completed cases", UITheme.success());

    private final RoundedPanel filterBar;
    private final RoundedPanel tableCard;

    private final ModernTextField searchField = new ModernTextField("Search by ID or location...");
    private final ModernComboBox<Object> statusFilter = new ModernComboBox<Object>();
    private final ModernComboBox<Object> categoryFilter = new ModernComboBox<Object>();

    private final DefaultTableModel tableModel;
    private final List<Complaint> displayedList = new ArrayList<Complaint>();

    public OfficerDashboardPanel(ComplaintService complaintService, CategoryService categoryService,
                                 Consumer<String> onViewComplaint, boolean historyOnly) {
        this.complaintService = complaintService;
        this.categoryService = categoryService;
        this.onViewComplaint = onViewComplaint;
        this.historyOnly = historyOnly;

        setLayout(new BorderLayout(0, 18));
        setBackground(UITheme.bgPrimary());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);

        if (!historyOnly) {
            JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
            statsGrid.setOpaque(false);
            statsGrid.add(totalCard);
            statsGrid.add(pendingCard);
            statsGrid.add(progressCard);
            statsGrid.add(resolvedCard);
            top.add(statsGrid, BorderLayout.NORTH);
        }

        filterBar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10), 12);
        filterBar.setBackground(UITheme.cardBg());
        searchField.setPreferredSize(new Dimension(260, 38));
        searchField.addActionListener(e -> applyFilters());
        filterBar.add(searchField);

        if (!historyOnly) {
            statusFilter.setPreferredSize(new Dimension(150, 38));
            statusFilter.addItem("All Statuses");
            statusFilter.addItem(ComplaintStatus.ASSIGNED);
            statusFilter.addItem(ComplaintStatus.IN_PROGRESS);
            statusFilter.addItem(ComplaintStatus.RESOLVED);
            filterBar.add(statusFilter);
        }

        categoryFilter.setPreferredSize(new Dimension(170, 38));
        filterBar.add(categoryFilter);

        ModernButton filterBtn = new ModernButton("Filter", ModernButton.Variant.PRIMARY);
        filterBtn.addActionListener(e -> applyFilters());
        ModernButton clearBtn = new ModernButton("Clear", ModernButton.Variant.SECONDARY);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            if (!historyOnly) statusFilter.setSelectedIndex(0);
            categoryFilter.setSelectedIndex(0);
            applyFilters();
        });
        filterBar.add(filterBtn);
        filterBar.add(clearBtn);
        top.add(filterBar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableCard = new RoundedPanel(new BorderLayout(), 12);
        tableCard.setBackground(UITheme.cardBg());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"Complaint ID", "Category", "Location", "Assigned Date", "Status", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 5;
            }
        };

        ModernTable table = new ModernTable(tableModel);
        table.setStatusColumn(4);
        table.setActionColumn(5, historyOnly ? "View" : "Process", row -> {
            if (row >= 0 && row < displayedList.size()) {
                onViewComplaint.accept(displayedList.get(row).getId());
            }
        });

        tableCard.add(ModernTable.wrapInScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        setBackground(UITheme.bgPrimary());
        filterBar.setBackground(UITheme.cardBg());
        tableCard.setBackground(UITheme.cardBg());

        Object prevCat = categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Categories");
        for (Category c : categoryService.getAllCategories()) {
            categoryFilter.addItem(c);
        }
        if (prevCat != null) categoryFilter.setSelectedItem(prevCat);

        try {
            HashMap<ComplaintStatus, Integer> stats = complaintService.getOfficerStatistics();
            int assigned = stats.getOrDefault(ComplaintStatus.ASSIGNED, 0);
            int inProg = stats.getOrDefault(ComplaintStatus.IN_PROGRESS, 0);
            int resolved = stats.getOrDefault(ComplaintStatus.RESOLVED, 0);
            totalCard.setValue(assigned + inProg + resolved);
            pendingCard.setValue(assigned);
            progressCard.setValue(inProg);
            resolvedCard.setValue(resolved);
            applyFilters();
        } catch (Exception ex) {
            Dialogs.showError(this, "Load Error", ex.getMessage());
        }
    }

    private void applyFilters() {
        try {
            List<Complaint> assigned = complaintService.getAssignedComplaints();
            ComplaintStatus status = historyOnly
                    ? ComplaintStatus.RESOLVED
                    : (statusFilter.getSelectedItem() instanceof ComplaintStatus
                        ? (ComplaintStatus) statusFilter.getSelectedItem() : null);
            String catId = categoryFilter.getSelectedItem() instanceof Category
                    ? ((Category) categoryFilter.getSelectedItem()).getId() : null;
            List<Complaint> filtered = complaintService.filterComplaints(assigned, searchField.getText(), status, catId);

            displayedList.clear();
            displayedList.addAll(filtered);
            tableModel.setRowCount(0);
            for (Complaint c : displayedList) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        categoryService.getCategoryNameById(c.getCategoryId()),
                        c.getLocation(),
                        UITheme.formatDate(c.getAssignedAt()),
                        c.getStatus(),
                        historyOnly ? "View" : "Process"
                });
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Filter Error", ex.getMessage());
        }
    }
}