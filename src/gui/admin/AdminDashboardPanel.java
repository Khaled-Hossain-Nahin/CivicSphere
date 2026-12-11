package gui.admin;

import gui.common.AssignOfficerDialog;
import gui.components.Dialogs;
import gui.components.ModernTable;
import gui.components.RoundedPanel;
import gui.components.SimpleBarChart;
import gui.components.SmoothScrollPane;
import gui.components.StatCard;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Complaint;
import model.ComplaintStatus;
import model.Role;
import model.User;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.UITheme;

public class AdminDashboardPanel extends JPanel {
    private final ComplaintService complaintService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final Consumer<String> onViewComplaint;
    private final Runnable onDataChanged;
    private final Runnable themeListener = this::refreshTheme;

    private final StatCard totalCard = new StatCard("Total Complaints", "0", "System-wide", UITheme.INFO);
    private final StatCard pendingCard = new StatCard("Pending", "0", "Unassigned", UITheme.WARNING);
    private final StatCard assignedCard = new StatCard("Assigned", "0", "Queued for field work", UITheme.INFO);
    private final StatCard progressCard = new StatCard("In Progress", "0", "Being worked on", UITheme.accent());
    private final StatCard resolvedCard = new StatCard("Resolved", "0", "Completed", UITheme.SUCCESS);
    private final StatCard citizensCard = new StatCard("Citizens", "0", "Registered accounts", UITheme.textPrimary());
    private final StatCard officersCard = new StatCard("Active Officers", "0", "Available for dispatch", UITheme.accent());

    private final SimpleBarChart categoryChart = new SimpleBarChart("Complaints by Category");
    private final SimpleBarChart statusChart = new SimpleBarChart("Complaints by Status");

    private final SmoothScrollPane.ScrollablePanel content;
    private final SmoothScrollPane scroll;
    private final List<JLabel> sectionTitleLabels = new ArrayList<JLabel>();

    private final DefaultTableModel waitingModel;
    private final DefaultTableModel recentModel;
    private final DefaultTableModel usersModel;
    private final List<Complaint> waitingList = new ArrayList<Complaint>();
    private final List<Complaint> recentList = new ArrayList<Complaint>();

    public AdminDashboardPanel(ComplaintService complaintService, UserService userService,
                               CategoryService categoryService, Consumer<String> onViewComplaint,
                               Runnable onDataChanged) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.onViewComplaint = onViewComplaint;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout());

        content = new SmoothScrollPane.ScrollablePanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JPanel row1 = new JPanel(new GridLayout(1, 4, 14, 0));
        row1.setOpaque(false);
        row1.setPreferredSize(new Dimension(800, 126));
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        row1.add(totalCard);
        row1.add(pendingCard);
        row1.add(assignedCard);
        row1.add(progressCard);

        JPanel row2 = new JPanel(new GridLayout(1, 3, 14, 0));
        row2.setOpaque(false);
        row2.setPreferredSize(new Dimension(800, 126));
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        row2.add(resolvedCard);
        row2.add(citizensCard);
        row2.add(officersCard);

        content.add(row1);
        content.add(Box.createVerticalStrut(14));
        content.add(row2);
        content.add(Box.createVerticalStrut(18));

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        chartsRow.setPreferredSize(new Dimension(800, 260));
        chartsRow.add(categoryChart);
        chartsRow.add(statusChart);
        content.add(chartsRow);
        content.add(Box.createVerticalStrut(18));

        waitingModel = new DefaultTableModel(new String[]{"ID", "Category", "Location", "Submitted", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 4; }
        };
        ModernTable waitingTable = new ModernTable(waitingModel);
        waitingTable.setActionColumn(4, "Assign", row -> {
            if (row >= 0 && row < waitingList.size()) {
                Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
                AssignOfficerDialog dlg = new AssignOfficerDialog(
                        owner, waitingList.get(row), complaintService, userService, categoryService);
                dlg.setVisible(true);
                if (dlg.isAssigned()) {
                    onDataChanged.run();
                }
            }
        });
        content.add(wrapTableCard("Complaints Waiting for Assignment", waitingTable, 220));
        content.add(Box.createVerticalStrut(18));

        recentModel = new DefaultTableModel(new String[]{"ID", "Category", "Status", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        ModernTable recentTable = new ModernTable(recentModel);
        recentTable.setStatusColumn(2);
        recentTable.setActionColumn(3, "View", row -> {
            if (row >= 0 && row < recentList.size()) {
                onViewComplaint.accept(recentList.get(row).getId());
            }
        });

        usersModel = new DefaultTableModel(new String[]{"Name", "Email", "Role", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ModernTable usersTable = new ModernTable(usersModel);
        usersTable.setActiveBadgeColumn(3);

        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomGrid.setOpaque(false);
        bottomGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));
        bottomGrid.add(wrapTableCard("Recent Complaints", recentTable, 250));
        bottomGrid.add(wrapTableCard("Recently Registered Users", usersTable, 250));
        content.add(bottomGrid);

        scroll = new SmoothScrollPane(content);
        add(scroll, BorderLayout.CENTER);

        refreshTheme();
        UITheme.addThemeListener(themeListener);
    }

    public void refreshTheme() {
        setBackground(UITheme.bg());
        if (content != null) {
            content.setBackground(UITheme.bg());
        }
        if (scroll != null && scroll.getViewport() != null) {
            scroll.getViewport().setBackground(UITheme.bg());
        }
        for (JLabel lbl : sectionTitleLabels) {
            lbl.setForeground(UITheme.textPrimary());
        }
        citizensCard.setForeground(UITheme.textPrimary());
        categoryChart.repaint();
        statusChart.repaint();
        revalidate();
        repaint();
    }

    private RoundedPanel wrapTableCard(String title, ModernTable table, int height) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), 12);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        card.setPreferredSize(new Dimension(400, height));
        JLabel lbl = new JLabel(title);
        lbl.setFont(UITheme.FONT_SUBTITLE);
        lbl.setForeground(UITheme.textPrimary());
        sectionTitleLabels.add(lbl);
        card.add(lbl, BorderLayout.NORTH);
        card.add(ModernTable.wrapInScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            List<Complaint> all = complaintService.getAllComplaints();
            HashMap<ComplaintStatus, Integer> st = complaintService.getStatusStatistics();
            HashMap<String, Integer> cats = complaintService.getCategoryStatistics();

            totalCard.setValue(all.size());
            pendingCard.setValue(st.getOrDefault(ComplaintStatus.PENDING, 0));
            assignedCard.setValue(st.getOrDefault(ComplaintStatus.ASSIGNED, 0));
            progressCard.setValue(st.getOrDefault(ComplaintStatus.IN_PROGRESS, 0));
            resolvedCard.setValue(st.getOrDefault(ComplaintStatus.RESOLVED, 0));
            citizensCard.setValue(userService.countByRole(Role.CITIZEN, false));
            officersCard.setValue(userService.countByRole(Role.OFFICER, true));

            categoryChart.setData(cats);
            LinkedHashMap<String, Integer> orderedStatus = new LinkedHashMap<String, Integer>();
            for (ComplaintStatus s : ComplaintStatus.values()) {
                orderedStatus.put(s.getDisplayName(), st.getOrDefault(s, 0));
            }
            statusChart.setData(orderedStatus);

            waitingList.clear();
            waitingModel.setRowCount(0);
            for (Complaint c : all) {
                if (c.getStatus() == ComplaintStatus.PENDING) {
                    waitingList.add(c);
                    waitingModel.addRow(new Object[]{
                            c.getId(), categoryService.getCategoryNameById(c.getCategoryId()),
                            c.getLocation(), UITheme.formatDate(c.getCreatedAt()), "Assign"
                    });
                }
            }

            recentList.clear();
            recentModel.setRowCount(0);
            int limit = Math.min(all.size(), 6);
            for (int i = 0; i < limit; i++) {
                Complaint c = all.get(i);
                recentList.add(c);
                recentModel.addRow(new Object[]{
                        c.getId(), categoryService.getCategoryNameById(c.getCategoryId()), c.getStatus(), "View"
                });
            }

            usersModel.setRowCount(0);
            List<User> users = userService.getAllUsers();
            int uLimit = Math.min(users.size(), 6);
            for (int i = 0; i < uLimit; i++) {
                User u = users.get(i);
                usersModel.addRow(new Object[]{u.getFullName(), u.getEmail(), u.getRole().getDisplayName(), u.isActive()});
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Dashboard Error", ex.getMessage());
        }
    }
}
