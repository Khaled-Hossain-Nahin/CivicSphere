package gui;

import gui.common.BrandSidePanel;
import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernPasswordField;
import gui.components.ModernTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import model.Citizen;
import service.AuthService;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.UITheme;

public class RegisterFrame extends JFrame {
    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ComplaintService complaintService;

    private final ModernTextField nameField = new ModernTextField("Enter your full name");
    private final ModernTextField emailField = new ModernTextField("you@example.com");
    private final ModernPasswordField passwordField = new ModernPasswordField("Minimum 6 characters");
    private final ModernPasswordField confirmField = new ModernPasswordField("Re-enter password");
    private final JLabel errorLabel = new JLabel(" ");
    private final ModernButton registerBtn = new ModernButton("Create Citizen Account", ModernButton.Variant.PRIMARY);

    public RegisterFrame(AuthService authService, UserService userService,
                         CategoryService categoryService, ComplaintService complaintService) {
        super("Civic Sphere - Citizen Registration");
        this.authService = authService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.complaintService = complaintService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 660);
        setMinimumSize(new Dimension(840, 600));
        setLocationRelativeTo(null);
        buildUI(false);
    }

    private void buildUI(boolean showPasswordsSelected) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.bgPrimary());
        root.add(new BrandSidePanel(), BorderLayout.WEST);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UITheme.bgPrimary());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 12));
        topBar.setOpaque(false);
        ModernButton themeBtn = new ModernButton(
                UITheme.isDark() ? "Light Mode" : "Dark Mode",
                ModernButton.Variant.SECONDARY
        );
        themeBtn.setFont(UITheme.FONT_SMALL);
        themeBtn.setPreferredSize(new Dimension(112, 32));
        themeBtn.addActionListener(e -> {
            UITheme.toggleMode();
            rebuildUI(showPasswordsSelected);
        });
        topBar.add(themeBtn);
        rightContainer.add(topBar, BorderLayout.NORTH);

        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(UITheme.cardBg());
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.border(), 1, true),
                BorderFactory.createEmptyBorder(28, 36, 28, 36)
        ));
        formCard.setPreferredSize(new Dimension(420, 540));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        JLabel heading = new JLabel("Citizen Registration");
        heading.setFont(UITheme.FONT_PAGE_TITLE);
        heading.setForeground(UITheme.textPrimary());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(heading, gbc);

        JLabel sub = new JLabel("Create an account to submit and track community issues.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.textSecondary());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 18, 0);
        formCard.add(sub, gbc);

        nameField.refreshTheme();
        emailField.refreshTheme();
        passwordField.refreshTheme();
        confirmField.refreshTheme();
        passwordField.setPasswordVisible(showPasswordsSelected);
        confirmField.setPasswordVisible(showPasswordsSelected);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(makeLabel("Full Name"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(nameField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(makeLabel("Email Address"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(emailField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(makeLabel("Password"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(passwordField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(makeLabel("Confirm Password"), gbc);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formCard.add(confirmField, gbc);

        JCheckBox showPass = new JCheckBox("Show passwords", showPasswordsSelected);
        showPass.setOpaque(false);
        showPass.setFont(UITheme.FONT_SMALL);
        showPass.setForeground(UITheme.textSecondary());
        showPass.addActionListener(e -> {
            boolean vis = showPass.isSelected();
            passwordField.setPasswordVisible(vis);
            confirmField.setPasswordVisible(vis);
        });
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        formCard.add(showPass, gbc);

        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.error());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        formCard.add(errorLabel, gbc);

        registerBtn.setPreferredSize(new Dimension(320, 42));
        registerBtn.addActionListener(e -> performRegister());
        gbc.gridy = row++;
        gbc.insets = new Insets(2, 0, 10, 0);
        formCard.add(registerBtn, gbc);

        ModernButton backLink = new ModernButton("Already have an account? Back to Sign In", ModernButton.Variant.GHOST);
        backLink.addActionListener(e -> {
            new LoginFrame(authService, userService, categoryService, complaintService).setVisible(true);
            dispose();
        });
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 0, 0);
        formCard.add(backLink, gbc);

        getRootPane().setDefaultButton(registerBtn);

        rightWrapper.add(formCard);
        rightContainer.add(rightWrapper, BorderLayout.CENTER);
        root.add(rightContainer, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void rebuildUI(boolean showPasswordsSelected) {
        buildUI(showPasswordsSelected);
        revalidate();
        repaint();
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.textPrimary());
        return l;
    }

    private void performRegister() {
        errorLabel.setText(" ");
        registerBtn.setEnabled(false);
        registerBtn.setText("Creating account...");

        final String fullName = nameField.getText();
        final String email = emailField.getText();
        final char[] password = passwordField.getPassword();
        final char[] confirm = confirmField.getPassword();

        SwingWorker<Citizen, Void> worker = new SwingWorker<Citizen, Void>() {
            @Override
            protected Citizen doInBackground() throws Exception {
                try {
                    return authService.registerCitizen(fullName, email, password, confirm);
                } finally {
                    Arrays.fill(password, '\0');
                    Arrays.fill(confirm, '\0');
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                    Dialogs.showSuccess(RegisterFrame.this, "Registration Successful",
                            "Your Citizen account has been created. You can now sign in.");
                    new LoginFrame(authService, userService, categoryService, complaintService).setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    errorLabel.setText(cause.getMessage());
                    registerBtn.setEnabled(true);
                    registerBtn.setText("Create Citizen Account");
                }
            }
        };
        worker.execute();
    }
}