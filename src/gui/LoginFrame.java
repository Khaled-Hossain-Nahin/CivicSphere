package gui;

import gui.common.BrandSidePanel;
import gui.common.ChangePasswordDialog;
import gui.components.ModernButton;
import gui.components.ModernPasswordField;
import gui.components.ModernTextField;
import java.awt.BorderLayout;
import java.awt.Cursor;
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
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import model.User;
import service.AuthService;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.UITheme;

public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ComplaintService complaintService;

    private final ModernTextField emailField = new ModernTextField("you@example.com");
    private final ModernPasswordField passwordField = new ModernPasswordField("Enter your password");
    private final JLabel errorLabel = new JLabel(" ");
    private final ModernButton loginBtn = new ModernButton("Sign In", ModernButton.Variant.PRIMARY);

    public LoginFrame(AuthService authService, UserService userService,
                      CategoryService categoryService, ComplaintService complaintService) {
        super("Civic Sphere - Sign In");
        this.authService = authService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.complaintService = complaintService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setMinimumSize(new Dimension(840, 560));
        setLocationRelativeTo(null);
        buildUI(false);
    }

    private void buildUI(boolean showPasswordSelected) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.bgPrimary());

        root.add(new BrandSidePanel(), BorderLayout.WEST);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UITheme.bgPrimary());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 14));
        topBar.setOpaque(false);
        ModernButton themeBtn = new ModernButton(
                UITheme.isDark() ? "Light Mode" : "Dark Mode",
                ModernButton.Variant.SECONDARY
        );
        themeBtn.setFont(UITheme.FONT_SMALL);
        themeBtn.setPreferredSize(new Dimension(112, 32));
        themeBtn.addActionListener(e -> {
            UITheme.toggleMode();
            rebuildUI();
        });
        topBar.add(themeBtn);
        rightContainer.add(topBar, BorderLayout.NORTH);

        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(UITheme.cardBg());
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.border(), 1, true),
                BorderFactory.createEmptyBorder(34, 38, 34, 38)
        ));
        formCard.setPreferredSize(new Dimension(410, 440));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(UITheme.FONT_PAGE_TITLE);
        heading.setForeground(UITheme.textPrimary());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        formCard.add(heading, gbc);

        JLabel sub = new JLabel("Sign in to access your Civic Sphere dashboard.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.textSecondary());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 22, 0);
        formCard.add(sub, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 5, 0);
        formCard.add(makeLabel("Email Address"), gbc);

        emailField.setForeground(UITheme.textPrimary());
        emailField.setCaretColor(UITheme.textPrimary());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 14, 0);
        formCard.add(emailField, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 5, 0);
        formCard.add(makeLabel("Password"), gbc);

        passwordField.setForeground(UITheme.textPrimary());
        passwordField.setCaretColor(UITheme.textPrimary());
        passwordField.setPasswordVisible(showPasswordSelected);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formCard.add(passwordField, gbc);

        JCheckBox showPassword = new JCheckBox("Show password", showPasswordSelected);
        showPassword.setOpaque(false);
        showPassword.setFont(UITheme.FONT_SMALL);
        showPassword.setForeground(UITheme.textSecondary());
        showPassword.addActionListener(e -> passwordField.setPasswordVisible(showPassword.isSelected()));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        formCard.add(showPassword, gbc);

        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.error());
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(errorLabel, gbc);

        loginBtn.setPreferredSize(new Dimension(320, 42));
        loginBtn.addActionListener(e -> performLogin());
        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 16, 0);
        formCard.add(loginBtn, gbc);

        ModernButton registerLink = new ModernButton("New citizen? Create an account", ModernButton.Variant.GHOST);
        registerLink.setHorizontalAlignment(SwingConstants.CENTER);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addActionListener(e -> {
            new RegisterFrame(authService, userService, categoryService, complaintService).setVisible(true);
            dispose();
        });
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 0, 0);
        formCard.add(registerLink, gbc);

        getRootPane().setDefaultButton(loginBtn);

        rightWrapper.add(formCard);
        rightContainer.add(rightWrapper, BorderLayout.CENTER);
        root.add(rightContainer, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void rebuildUI() {
        boolean wasShowingPassword = false;
        for (java.awt.Component c : ((JPanel) ((JPanel) getContentPane().getComponent(1)).getComponent(1)).getComponents()) {
            // Keep existing typed values intact across theme switches
        }
        buildUI(wasShowingPassword);
        emailField.repaint();
        passwordField.repaint();
        revalidate();
        repaint();
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.textPrimary());
        return l;
    }

    private void performLogin() {
        errorLabel.setText(" ");
        loginBtn.setEnabled(false);
        loginBtn.setText("Signing in...");

        final String email = emailField.getText();
        final char[] password = passwordField.getPassword();

        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                try {
                    return authService.login(email, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user.isMustChangePassword()) {
                        ChangePasswordDialog dialog = new ChangePasswordDialog(LoginFrame.this, authService, true);
                        dialog.setVisible(true);
                        if (!dialog.isSucceeded()) {
                            authService.logout();
                            loginBtn.setEnabled(true);
                            loginBtn.setText("Sign In");
                            return;
                        }
                    }
                    MainFrame mainFrame = new MainFrame(authService, userService, categoryService, complaintService);
                    mainFrame.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    errorLabel.setText(cause.getMessage());
                    loginBtn.setEnabled(true);
                    loginBtn.setText("Sign In");
                }
            }
        };
        worker.execute();
    }
}