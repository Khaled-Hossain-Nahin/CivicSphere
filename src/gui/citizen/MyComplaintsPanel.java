package gui.citizen;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernComboBox;
import gui.components.ModernTable;
import gui.components.ModernTextField;
import gui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Category;
import model.Complaint;
import model.ComplaintStatus;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.UITheme;

public class MyComplaintsPanel extends JPanel {
    private final ComplaintService complaintService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final Consumer<String> onViewComplaint;
    private final Runnable onReportClicked;

    private final ModernTextField searchField = new ModernTextField("Search by ID, location, or description...");
    private final ModernComboBox<Object> statusFilter = new ModernComboBox<Object>();
    private final ModernComboBox<Object> categoryFilter = new ModernComboBox<Object>();

    private final DefaultTableModel tableModel;
    private final List<Complaint> displayedList = new ArrayList<Complaint>();
    private final CardLayout contentCards = new CardLayout();
    private final JPanel tableOrEmpty = new JPanel(contentCards);
    private final JPanel emptyPanel = new JPanel(new GridBagLayout());

    public MyComplaintsPanel(ComplaintService complaintService, CategoryService categoryService,
                             UserService userService, Consumer<String> onViewComplaint, Runnable onReportClicked) {
        this.complaintService = complaintService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.onViewComplaint = onViewComplaint;
        this.onReportClicked = onReportClicked;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.bgPrimary());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        RoundedPanel filterCard = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10), 12);
        filterCard.setBackground(UITheme.cardBg());
        filterCard.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        searchField.setPreferredSize(new Dimension(280, 38));
        searchField.addActionListener(e -> applyFilters());

        statusFilter.setPreferredSize(new Dimension(150, 38));
        statusFilter.addItem("All Statuses");
        for (ComplaintStatus s : ComplaintStatus.values()) {
            statusFilter.addItem(s);
        }

        categoryFilter.setPreferredSize(new Dimension(170, 38));

        ModernButton searchBtn = new ModernButton("Filter", ModernButton.Variant.PRIMARY);
        searchBtn.addActionListener(e -> applyFilters());

        ModernButton clearBtn = new ModernButton("Clear Filters", ModernButton.Variant.SECONDARY);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            categoryFilter.setSelectedIndex(0);
            applyFilters();
        });

        filterCard.add(searchField);
        filterCard.add(statusFilter);
        filterCard.add(categoryFilter);
        filterCard.add(searchBtn);
        filterCard.add(clearBtn);
        add(filterCard, BorderLayout.NORTH);

        RoundedPanel listCard = new RoundedPanel(new BorderLayout(), 12);
        listCard.setBackground(UITheme.cardBg());
        listCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"Complaint ID", "Category", "Location", "Date Submitted", "Assigned Officer", "Current Status", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        ModernTable table = new ModernTable(tableModel);
        table.setStatusColumn(5);
        table.setActionColumn(6, "View", row -> {
            if (row >= 0 && row < displayedList.size()) {
                onViewComplaint.accept(displayedList.get(row).getId());
            }
        });

        emptyPanel.setBackground(UITheme.cardBg());
        JPanel emptyBox = new JPanel();
        emptyBox.setOpaque(false);
        emptyBox.setLayout(new BoxLayout(emptyBox, BoxLayout.Y_AXIS));
        JLabel emptyTitle = new JLabel("No Complaints Found");
        emptyTitle.setFont(UITheme.FONT_SECTION_TITLE);
        emptyTitle.setForeground(UITheme.textPrimary());
        emptyTitle.setAlignmentX(CENTER_ALIGNMENT);
        JLabel emptySub = new JLabel("You have not submitted any complaints matching the current criteria.");
        emptySub.setFont(UITheme.FONT_BODY);
        emptySub.setForeground(UITheme.textSecondary());
        emptySub.setAlignmentX(CENTER_ALIGNMENT);
        ModernButton reportNow = new ModernButton("Report a Problem", ModernButton.Variant.PRIMARY);
        reportNow.setAlignmentX(CENTER_ALIGNMENT);
        reportNow.addActionListener(e -> onReportClicked.run());
        emptyBox.add(emptyTitle);
        emptyBox.add(Box.createVerticalStrut(6));
        emptyBox.add(emptySub);
        emptyBox.add(Box.createVerticalStrut(14));
        emptyBox.add(reportNow);
        emptyPanel.add(emptyBox);

        tableOrEmpty.setOpaque(false);
        tableOrEmpty.add(ModernTable.wrapInScrollPane(table), "TABLE");
        tableOrEmpty.add(emptyPanel, "EMPTY");
        listCard.add(tableOrEmpty, BorderLayout.CENTER);
        add(listCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        setBackground(UITheme.bgPrimary());
        emptyPanel.setBackground(UITheme.cardBg());
        Object prevCat = categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Categories");
        for (Category c : categoryService.getAllCategories()) {
            categoryFilter.addItem(c);
        }
        if (prevCat != null) {
            categoryFilter.setSelectedItem(prevCat);
        }
        applyFilters();
    }

    private void applyFilters() {
        try {
            List<Complaint> mine = complaintService.getComplaintsForCitizen();
            ComplaintStatus status = statusFilter.getSelectedItem() instanceof ComplaintStatus
                    ? (ComplaintStatus) statusFilter.getSelectedItem() : null;
            String catId = categoryFilter.getSelectedItem() instanceof Category
                    ? ((Category) categoryFilter.getSelectedItem()).getId() : null;
            List<Complaint> filtered = complaintService.filterComplaints(mine, searchField.getText(), status, catId);

            displayedList.clear();
            displayedList.addAll(filtered);
            tableModel.setRowCount(0);

            if (displayedList.isEmpty()) {
                contentCards.show(tableOrEmpty, "EMPTY");
                return;
            }

            contentCards.show(tableOrEmpty, "TABLE");
            for (Complaint c : displayedList) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        categoryService.getCategoryNameById(c.getCategoryId()),
                        c.getLocation(),
                        UITheme.formatDate(c.getCreatedAt()),
                        c.getAssignedOfficerId() == null ? "Pending Assignment" : userService.getUserNameById(c.getAssignedOfficerId()),
                        c.getStatus(),
                        "View"
                });
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Filter Error", ex.getMessage());
        }
    }
}