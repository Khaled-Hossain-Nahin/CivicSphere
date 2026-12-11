package gui.common;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import service.AuthService;
import util.UITheme;

public class ChangePasswordDialog extends JDialog {
    private final AuthService authService;
    private final boolean forced;
    private boolean succeeded = false;

    private final ModernPasswordField currentField = new ModernPasswordField("Enter current password");
    private final ModernPasswordField newField = new ModernPasswordField("Enter new password (min 6 chars)");
    private final ModernPasswordField confirmField = new ModernPasswordField("Confirm new password");
    private final JLabel errorLabel = new JLabel(" ");

    public ChangePasswordDialog(Frame owner, AuthService authService, boolean forced) {
        super(owner, forced ? "Password Change Required" : "Change Password", true);
        this.authService = authService;
        this.forced = forced;
        buildUI();
        setSize(490, 460);
        setLocationRelativeTo(owner);
        setResizable(false);
        if (forced) {
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UITheme.cardBg());
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        JLabel title = new JLabel(forced ? "Update Default Administrator Password" : "Change Your Password");
        title.setFont(UITheme.FONT_SECTION_TITLE);
        title.setForeground(UITheme.textPrimary());
        JLabel sub = new JLabel("<html><body style='width:390px'>" + (forced
                ? "For security, you must change the default initial password before continuing."
                : "Choose a strong password with at least 6 characters.") + "</body></html>");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.textSecondary());
        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int row = 0;
        gbc.gridy = row++;
        gbc.insets = new Insets(6, 0, 3, 0);
        form.add(makeLabel("Current Password"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(currentField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 3, 0);
        form.add(makeLabel("New Password"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(newField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 3, 0);
        form.add(makeLabel("Confirm New Password"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(confirmField, gbc);

        JCheckBox showPass = new JCheckBox("Show passwords");
        showPass.setOpaque(false);
        showPass.setFont(UITheme.FONT_SMALL);
        showPass.setForeground(UITheme.textSecondary());
        showPass.addActionListener(e -> {
            boolean vis = showPass.isSelected();
            currentField.setPasswordVisible(vis);
            newField.setPasswordVisible(vis);
            confirmField.setPasswordVisible(vis);
        });
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(showPass, gbc);

        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.error());
        gbc.gridy = row;
        gbc.insets = new Insets(2, 0, 4, 0);
        form.add(errorLabel, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        if (!forced) {
            ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
            cancelBtn.addActionListener(e -> dispose());
            actions.add(cancelBtn);
        }
        ModernButton saveBtn = new ModernButton("Update Password", ModernButton.Variant.PRIMARY);
        saveBtn.addActionListener(e -> handleSubmit(saveBtn));
        actions.add(saveBtn);

        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.textPrimary());
        return l;
    }

    private void setErrorText(String message) {
        if (message == null || message.trim().isEmpty()) {
            errorLabel.setText(" ");
        } else {
            errorLabel.setText("<html><body style='width:390px'>" + message + "</body></html>");
        }
    }

    private void handleSubmit(ModernButton btn) {
        setErrorText(" ");
        btn.setEnabled(false);
        try {
            authService.changePassword(currentField.getPassword(), newField.getPassword(), confirmField.getPassword());
            succeeded = true;
            Dialogs.showSuccess(this, "Password Updated", "Your password has been updated securely.");
            dispose();
        } catch (Exception ex) {
            setErrorText(ex.getMessage());
            btn.setEnabled(true);
        }
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}