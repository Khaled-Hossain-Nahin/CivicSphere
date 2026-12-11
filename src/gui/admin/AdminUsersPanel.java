package gui.admin;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernPasswordField;
import gui.components.ModernTable;
import gui.components.ModernTextField;
import gui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;
import model.Officer;
import model.Role;
import model.User;
import service.UserService;
import util.UITheme;

public class AdminUsersPanel extends JPanel {
    private final UserService userService;
    private final Runnable onDataChanged;

    private final DefaultTableModel citizenModel;
    private final DefaultTableModel officerModel;
    private final ModernTable citizenTable;
    private final ModernTable officerTable;
    private final List<User> citizenList = new ArrayList<User>();
    private final List<User> officerList = new ArrayList<User>();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel titleLabel;

    public AdminUsersPanel(UserService userService, Runnable onDataChanged) {
        this.userService = userService;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setOpaque(true);
        setBackground(currentPageBg());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        RoundedPanel toolbar = new RoundedPanel(new BorderLayout(), 12);
        toolbar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        titleLabel = new JLabel("Manage Citizens & Field Officers");
        titleLabel.setFont(UITheme.FONT_SECTION_TITLE);
        titleLabel.setForeground(UITheme.textPrimary());
        toolbar.add(titleLabel, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        ModernButton editBtn = new ModernButton("Edit Selected", ModernButton.Variant.SECONDARY);
        editBtn.addActionListener(e -> handleEditSelected());

        ModernButton toggleBtn = new ModernButton("Activate / Deactivate", ModernButton.Variant.SECONDARY);
        toggleBtn.addActionListener(e -> handleToggleActive());

        ModernButton createOfficerBtn = new ModernButton("+ Create Officer", ModernButton.Variant.PRIMARY);
        createOfficerBtn.addActionListener(e -> openCreateOfficerDialog());

        btns.add(editBtn);
        btns.add(toggleBtn);
        btns.add(createOfficerBtn);
        toolbar.add(btns, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        String[] citizenCols = {"User ID", "Full Name", "Email", "Role", "Status", "Registered Date"};
        citizenModel = new DefaultTableModel(citizenCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        citizenTable = new ModernTable(citizenModel);
        citizenTable.setActiveBadgeColumn(4);

        String[] officerCols = {"User ID", "Full Name", "Email", "Department", "Status", "Registered Date"};
        officerModel = new DefaultTableModel(officerCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        officerTable = new ModernTable(officerModel);
        officerTable.setActiveBadgeColumn(4);

        tabs.setFont(UITheme.FONT_BODY_BOLD);
        tabs.setOpaque(false);
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Color bg = UITheme.cardBg();
                if (isSelected) {
                    bg = isDarkTheme() ? Color.decode("#16253B") : Color.decode("#EBF0FF");
                }
                g.setColor(bg);
                g.fillRect(x, y, w, h);
                if (isSelected) {
                    g.setColor(isDarkTheme() ? Color.decode("#00D9FF") : Color.decode("#315BFF"));
                    g.fillRect(x, y + h - 3, w, 3);
                }
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isDarkTheme() ? Color.decode("#263A55") : Color.decode("#E5EAF1"));
                g.drawRect(x, y, w - 1, h - 1);
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font,
                                     FontMetrics metrics, int tabIndex, String title,
                                     Rectangle textRect, boolean isSelected) {
                g.setFont(font);
                g.setColor(isSelected ? UITheme.textPrimary() : UITheme.textSecondary());
                g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }
        });

        tabs.addTab("Citizens", ModernTable.wrapInScrollPane(citizenTable));
        tabs.addTab("Officers", ModernTable.wrapInScrollPane(officerTable));

        RoundedPanel card = new RoundedPanel(new BorderLayout(), 12);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));
        card.add(tabs, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    private boolean isDarkTheme() {
        Color c = UITheme.cardBg();
        return c != null && c.getRed() < 128;
    }

    private Color currentPageBg() {
        return isDarkTheme() ? Color.decode("#050B16") : Color.decode("#F5F7FB");
    }

    @Override
    protected void paintComponent(Graphics g) {
        setBackground(currentPageBg());
        if (titleLabel != null) {
            titleLabel.setForeground(UITheme.textPrimary());
        }
        tabs.setBackground(UITheme.cardBg());
        tabs.setForeground(UITheme.textPrimary());
        super.paintComponent(g);
    }

    private User getSelectedUser() {
        if (tabs.getSelectedIndex() == 0) {
            int r = citizenTable.getSelectedRow();
            return (r >= 0 && r < citizenList.size()) ? citizenList.get(r) : null;
        } else {
            int r = officerTable.getSelectedRow();
            return (r >= 0 && r < officerList.size()) ? officerList.get(r) : null;
        }
    }

    private void handleToggleActive() {
        User target = getSelectedUser();
        if (target == null) {
            Dialogs.showWarning(this, "No Selection", "Please select a user row first.");
            return;
        }
        boolean nextState = !target.isActive();
        String action = nextState ? "activate" : "deactivate";
        if (!Dialogs.confirm(this, "Confirm Status Change",
                "Are you sure you want to " + action + " the account for " + target.getFullName() + "?")) {
            return;
        }
        try {
            userService.setUserActive(target.getId(), nextState);
            Dialogs.showSuccess(this, "Account Updated", target.getFullName() + " is now " + (nextState ? "Active" : "Inactive") + ".");
            onDataChanged.run();
        } catch (Exception ex) {
            Dialogs.showError(this, "Error", ex.getMessage());
        }
    }

    private void handleEditSelected() {
        User target = getSelectedUser();
        if (target == null) {
            Dialogs.showWarning(this, "No Selection", "Please select a user row to edit.");
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Edit User Details", true);
        dlg.setSize(440, target instanceof Officer ? 360 : 300);
        dlg.setLocationRelativeTo(owner);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.cardBg());
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        ModernTextField nameField = new ModernTextField();
        nameField.setText(target.getFullName());
        ModernTextField emailField = new ModernTextField();
        emailField.setText(target.getEmail());
        ModernTextField deptField = new ModernTextField("e.g., Roads & Infrastructure");
        if (target instanceof Officer) {
            deptField.setText(((Officer) target).getDepartment());
        }

        int row = 0;
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0);
        form.add(makeLabel("Full Name"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        form.add(nameField, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0);
        form.add(makeLabel("Email Address"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        form.add(emailField, gbc);

        if (target instanceof Officer) {
            gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0);
            form.add(makeLabel("Department"), gbc);
            gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
            form.add(deptField, gbc);
        }
        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancel.addActionListener(e -> dlg.dispose());
        ModernButton save = new ModernButton("Save Changes", ModernButton.Variant.PRIMARY);
        save.addActionListener(e -> {
            try {
                userService.updateUser(target.getId(), nameField.getText(), emailField.getText(),
                        target instanceof Officer ? deptField.getText() : null);
                Dialogs.showSuccess(dlg, "User Updated", "Account details saved successfully.");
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

    private void openCreateOfficerDialog() {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Create Officer Account", true);
        dlg.setSize(450, 440);
        dlg.setLocationRelativeTo(owner);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.cardBg());
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("New Field Officer Account");
        title.setFont(UITheme.FONT_SECTION_TITLE);
        title.setForeground(UITheme.textPrimary());
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        ModernTextField nameField = new ModernTextField("Officer full name");
        ModernTextField emailField = new ModernTextField("officer@community.local");
        ModernTextField deptField = new ModernTextField("e.g., Electrical & Street Lighting");
        ModernPasswordField passField = new ModernPasswordField("Temporary password (min 6 chars)");

        int row = 0;
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0); form.add(makeLabel("Full Name *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0); form.add(nameField, gbc);
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0); form.add(makeLabel("Email Address *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0); form.add(emailField, gbc);
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0); form.add(makeLabel("Department"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0); form.add(deptField, gbc);
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 4, 0); form.add(makeLabel("Initial Password *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 6, 0); form.add(passField, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancel.addActionListener(e -> dlg.dispose());
        ModernButton create = new ModernButton("Create Officer", ModernButton.Variant.PRIMARY);
        create.addActionListener(e -> {
            try {
                Officer created = userService.createOfficer(nameField.getText(), emailField.getText(),
                        deptField.getText(), passField.getPassword());
                Dialogs.showSuccess(dlg, "Officer Created",
                        "Officer account for " + created.getFullName() + " (" + created.getEmail() + ") is ready.");
                dlg.dispose();
                tabs.setSelectedIndex(1);
                onDataChanged.run();
            } catch (Exception ex) {
                Dialogs.showError(dlg, "Creation Failed", ex.getMessage());
            }
        });
        actions.add(cancel);
        actions.add(create);
        root.add(actions, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.setVisible(true);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.textPrimary());
        return l;
    }

    public void refreshData() {
        try {
            citizenList.clear();
            citizenList.addAll(userService.getUsersByRole(Role.CITIZEN));
            citizenModel.setRowCount(0);
            for (User u : citizenList) {
                citizenModel.addRow(new Object[]{
                        u.getId(), u.getFullName(), u.getEmail(), u.getRole().getDisplayName(),
                        u.isActive(), UITheme.formatDate(u.getRegisteredAt())
                });
            }

            officerList.clear();
            officerList.addAll(userService.getUsersByRole(Role.OFFICER));
            officerModel.setRowCount(0);
            for (User u : officerList) {
                String dept = (u instanceof Officer) ? ((Officer) u).getDepartment() : "-";
                officerModel.addRow(new Object[]{
                        u.getId(), u.getFullName(), u.getEmail(), dept,
                        u.isActive(), UITheme.formatDate(u.getRegisteredAt())
                });
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Load Error", ex.getMessage());
        }
    }
}
