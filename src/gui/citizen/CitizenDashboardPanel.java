package gui.citizen;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernTable;
import gui.components.RoundedPanel;
import gui.components.StatCard;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Complaint;
import model.ComplaintStatus;
import model.User;
import service.CategoryService;
import service.ComplaintService;
import util.Session;
import util.UITheme;

public class CitizenDashboardPanel extends JPanel {
    private final ComplaintService complaintService;
    private final CategoryService categoryService;
    private final Runnable onReportClicked;
    private final Consumer<String> onViewComplaint;

    private final JLabel welcomeLabel = new JLabel();
    private final StatCard totalCard = new StatCard("Total Complaints", "0", "All submitted reports", UITheme.info());
    private final StatCard pendingCard = new StatCard("Pending", "0", "Awaiting assignment", UITheme.warning());
    private final StatCard progressCard = new StatCard("In Progress", "0", "Assigned or active work", UITheme.neonHighlight());
    private final StatCard resolvedCard = new StatCard("Resolved", "0", "Completed issues", UITheme.success());

    private final DefaultTableModel tableModel;
    private final List<Complaint> recentList = new ArrayList<Complaint>();

    public CitizenDashboardPanel(ComplaintService complaintService, CategoryService categoryService,
                                 Runnable onReportClicked, Consumer<String> onViewComplaint) {
        this.complaintService = complaintService;
        this.categoryService = categoryService;
        this.onReportClicked = onReportClicked;
        this.onViewComplaint = onViewComplaint;

        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.bgPrimary());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        RoundedPanel banner = new RoundedPanel(new BorderLayout(16, 0), 12);
        banner.setBackground(UITheme.cardBg());
        banner.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel bannerText = new JPanel();
        bannerText.setOpaque(false);
        bannerText.setLayout(new BoxLayout(bannerText, BoxLayout.Y_AXIS));
        welcomeLabel.setFont(UITheme.FONT_PAGE_TITLE);
        welcomeLabel.setForeground(UITheme.textPrimary());
        JLabel sub = new JLabel("Help keep your neighborhood safe and clean by reporting local problems.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.textSecondary());
        bannerText.add(welcomeLabel);
        bannerText.add(Box.createVerticalStrut(4));
        bannerText.add(sub);
        banner.add(bannerText, BorderLayout.CENTER);

        ModernButton reportBtn = new ModernButton("+ Report a Problem", ModernButton.Variant.PRIMARY);
        reportBtn.setPreferredSize(new Dimension(178, 42));
        reportBtn.addActionListener(e -> onReportClicked.run());
        banner.add(reportBtn, BorderLayout.EAST);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(totalCard);
        statsGrid.add(pendingCard);
        statsGrid.add(progressCard);
        statsGrid.add(resolvedCard);

        JPanel topSection = new JPanel(new BorderLayout(0, 16));
        topSection.setOpaque(false);
        topSection.add(banner, BorderLayout.NORTH);
        topSection.add(statsGrid, BorderLayout.CENTER);
        add(topSection, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 12), 12);
        tableCard.setBackground(UITheme.cardBg());
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel tableTitle = new JLabel("Recent Complaints");
        tableTitle.setFont(UITheme.FONT_SECTION_TITLE);
        tableTitle.setForeground(UITheme.textPrimary());
        tableCard.add(tableTitle, BorderLayout.NORTH);

        String[] cols = {"Complaint ID", "Category", "Location", "Date Submitted", "Status", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        ModernTable table = new ModernTable(tableModel);
        table.setStatusColumn(4);
        table.setActionColumn(5, "View", row -> {
            if (row >= 0 && row < recentList.size()) {
                onViewComplaint.accept(recentList.get(row).getId());
            }
        });

        tableCard.add(ModernTable.wrapInScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        setBackground(UITheme.bgPrimary());
        User current = Session.getCurrentUser();
        if (current != null) {
            welcomeLabel.setText("Welcome back, " + current.getFullName());
        }
        try {
            HashMap<ComplaintStatus, Integer> stats = complaintService.getCitizenStatistics();
            List<Complaint> mine = complaintService.getComplaintsForCitizen();

            int pending = stats.getOrDefault(ComplaintStatus.PENDING, 0);
            int assigned = stats.getOrDefault(ComplaintStatus.ASSIGNED, 0);
            int inProg = stats.getOrDefault(ComplaintStatus.IN_PROGRESS, 0);
            int resolved = stats.getOrDefault(ComplaintStatus.RESOLVED, 0);

            totalCard.setValue(mine.size());
            pendingCard.setValue(pending);
            progressCard.setValue(assigned + inProg);
            resolvedCard.setValue(resolved);

            recentList.clear();
            tableModel.setRowCount(0);
            int limit = Math.min(mine.size(), 8);
            for (int i = 0; i < limit; i++) {
                Complaint c = mine.get(i);
                recentList.add(c);
                tableModel.addRow(new Object[]{
                        c.getId(),
                        categoryService.getCategoryNameById(c.getCategoryId()),
                        c.getLocation(),
                        UITheme.formatDate(c.getCreatedAt()),
                        c.getStatus(),
                        "View"
                });
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Load Error", ex.getMessage());
        }
    }
}