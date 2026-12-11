package gui;

import gui.admin.AdminCategoriesPanel;
import gui.admin.AdminComplaintsPanel;
import gui.admin.AdminDashboardPanel;
import gui.admin.AdminUsersPanel;
import gui.citizen.CitizenDashboardPanel;
import gui.citizen.MyComplaintsPanel;
import gui.citizen.SubmitComplaintPanel;
import gui.common.ChangePasswordDialog;
import gui.common.ComplaintDetailsPanel;
import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.SidebarNavItem;
import gui.officer.OfficerDashboardPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Complaint;
import model.Role;
import model.User;
import service.AuthService;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.Session;
import util.UITheme;

public class MainFrame extends JFrame {
    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ComplaintService complaintService;
    private final User currentUser;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Map<String, SidebarNavItem> navButtons;
    private Map<String, String> pageTitles;
    private Map<String, String> pageSubtitles;

    private JLabel topTitleLabel;
    private JLabel topSubLabel;

    private String activeCard = "";
    private String previousCard = "";
    private String currentDetailsComplaintId = null;

    private ComplaintDetailsPanel detailsPanel;
    private CitizenDashboardPanel citizenDashboard;
    private SubmitComplaintPanel submitComplaintPanel;
    private MyComplaintsPanel myComplaintsPanel;
    private OfficerDashboardPanel officerDashboard;
    private OfficerDashboardPanel officerHistoryPanel;
    private AdminDashboardPanel adminDashboard;
    private AdminComplaintsPanel adminComplaintsPanel;
    private AdminUsersPanel adminUsersPanel;
    private AdminCategoriesPanel adminCategoriesPanel;

    public MainFrame(AuthService authService, UserService userService,
                     CategoryService categoryService, ComplaintService complaintService) {
        super("Civic Sphere - Smart Community Reporting System");
        this.authService = authService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.complaintService = complaintService;
        this.currentUser = Session.getCurrentUser();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        buildLayout();
        showInitialScreen();
    }

    private void buildLayout() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        navButtons = new LinkedHashMap<String, SidebarNavItem>();
        pageTitles = new LinkedHashMap<String, String>();
        pageSubtitles = new LinkedHashMap<String, String>();
        topTitleLabel = new JLabel();
        topSubLabel = new JLabel();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.bgPrimary());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.bgSidebar());
        sidebar.setPreferredSize(new Dimension(246, 900));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.border()));

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setBorder(BorderFactory.createEmptyBorder(24, 22, 24, 18));
        JLabel brandTitle = new JLabel("Civic Sphere");
        brandTitle.setFont(UITheme.FONT_BRAND);
        brandTitle.setForeground(UITheme.textOnDark());
        JLabel brandSub = new JLabel("Smart Community System");
        brandSub.setFont(UITheme.FONT_SMALL);
        brandSub.setForeground(UITheme.neonHighlight());
        brandBox.add(brandTitle);
        brandBox.add(Box.createVerticalStrut(3));
        brandBox.add(brandSub);
        sidebar.add(brandBox, BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(BorderFactory.createEmptyBorder(6, 0, 12, 0));

        detailsPanel = new ComplaintDetailsPanel(
                complaintService, userService, categoryService,
                () -> navigateTo(previousCard.isEmpty() ? getDefaultCard() : previousCard),
                this::refreshAllRolePanels,
                this::openEditComplaint
        );
        contentPanel.add(detailsPanel, "DETAILS");
        pageTitles.put("DETAILS", "Complaint Details");
        pageSubtitles.put("DETAILS", "Full record, attached evidence, resolution details, and status timeline.");

        Role role = currentUser.getRole();
        if (role == Role.CITIZEN) {
            citizenDashboard = new CitizenDashboardPanel(
                    complaintService, categoryService,
                    this::openNewComplaintForm,
                    this::openComplaintDetails
            );
            submitComplaintPanel = new SubmitComplaintPanel(
                    complaintService, categoryService,
                    () -> {
                        refreshAllRolePanels();
                        navigateTo("CITIZEN_LIST");
                    },
                    () -> navigateTo("CITIZEN_DASH")
            );
            submitComplaintPanel.refreshCategories();

            myComplaintsPanel = new MyComplaintsPanel(
                    complaintService, categoryService, userService,
                    this::openComplaintDetails,
                    this::openNewComplaintForm
            );

            registerPage(navList, "CITIZEN_DASH", "Dashboard", currentUser.getDashboardTitle(),
                    currentUser.getRoleDescription(), SidebarNavItem.IconType.DASHBOARD, citizenDashboard);
            registerPage(navList, "CITIZEN_SUBMIT", "Report a Problem", "Report a Community Problem",
                    "Report a local issue to community administrators.", SidebarNavItem.IconType.REPORT, submitComplaintPanel);
            registerPage(navList, "CITIZEN_LIST", "My Complaints", "My Submitted Complaints",
                    "Search, filter, edit, and track all issues you have reported.", SidebarNavItem.IconType.LIST, myComplaintsPanel);
        } else if (role == Role.OFFICER) {
            officerDashboard = new OfficerDashboardPanel(
                    complaintService, categoryService, this::openComplaintDetails, false);
            officerHistoryPanel = new OfficerDashboardPanel(
                    complaintService, categoryService, this::openComplaintDetails, true);

            registerPage(navList, "OFFICER_DASH", "Assigned Work", currentUser.getDashboardTitle(),
                    currentUser.getRoleDescription(), SidebarNavItem.IconType.DASHBOARD, officerDashboard);
            registerPage(navList, "OFFICER_HIST", "Resolved History", "Previously Handled Complaints",
                    "Archive of complaints you have resolved.", SidebarNavItem.IconType.HISTORY, officerHistoryPanel);
        } else if (role == Role.ADMIN) {
            adminDashboard = new AdminDashboardPanel(
                    complaintService, userService, categoryService,
                    this::openComplaintDetails, this::refreshAllRolePanels);
            adminComplaintsPanel = new AdminComplaintsPanel(
                    complaintService, userService, categoryService,
                    this::openComplaintDetails, this::refreshAllRolePanels);
            adminUsersPanel = new AdminUsersPanel(userService, this::refreshAllRolePanels);
            adminCategoriesPanel = new AdminCategoriesPanel(categoryService, this::refreshAllRolePanels);

            registerPage(navList, "ADMIN_DASH", "Overview", currentUser.getDashboardTitle(),
                    currentUser.getRoleDescription(), SidebarNavItem.IconType.DASHBOARD, adminDashboard);
            registerPage(navList, "ADMIN_COMPLAINTS", "Complaints", "Complaint Management",
                    "Review, filter, assign, and reassign community complaints.", SidebarNavItem.IconType.LIST, adminComplaintsPanel);
            registerPage(navList, "ADMIN_USERS", "Users", "User & Officer Management",
                    "Create officer accounts, edit user details, and manage account status.", SidebarNavItem.IconType.USERS, adminUsersPanel);
            registerPage(navList, "ADMIN_CATEGORIES", "Categories", "Category Management",
                    "Configure active complaint categories available to citizens.", SidebarNavItem.IconType.CATEGORIES, adminCategoriesPanel);
        }

        sidebar.add(navList, BorderLayout.CENTER);

        JPanel bottomNav = new JPanel();
        bottomNav.setOpaque(false);
        bottomNav.setLayout(new BoxLayout(bottomNav, BoxLayout.Y_AXIS));
        bottomNav.setBorder(BorderFactory.createEmptyBorder(12, 0, 18, 0));
        SidebarNavItem logoutItem = new SidebarNavItem("Log Out", SidebarNavItem.IconType.LOGOUT);
        logoutItem.addActionListener(e -> handleLogout());
        bottomNav.add(logoutItem);
        sidebar.add(bottomNav, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UITheme.bgPrimary());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.cardBg());
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.border()),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        topTitleLabel.setFont(UITheme.FONT_PAGE_TITLE);
        topTitleLabel.setForeground(UITheme.textPrimary());
        topSubLabel.setFont(UITheme.FONT_SMALL);
        topSubLabel.setForeground(UITheme.textSecondary());
        titleStack.add(topTitleLabel);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(topSubLabel);
        topBar.add(titleStack, BorderLayout.WEST);

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        userBox.setOpaque(false);

        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        JLabel nameLbl = new JLabel(currentUser.getFullName());
        nameLbl.setFont(UITheme.FONT_BODY_BOLD);
        nameLbl.setForeground(UITheme.textPrimary());
        JLabel roleLbl = new JLabel(currentUser.getRole().getDisplayName() + "  -  " + currentUser.getEmail());
        roleLbl.setFont(UITheme.FONT_SMALL);
        roleLbl.setForeground(UITheme.textSecondary());
        userText.add(nameLbl);
        userText.add(roleLbl);

        ModernButton themeToggleBtn = new ModernButton(
                UITheme.isDark() ? "Light Mode" : "Dark Mode",
                ModernButton.Variant.SECONDARY
        );
        themeToggleBtn.setFont(UITheme.FONT_SMALL);
        themeToggleBtn.setPreferredSize(new Dimension(112, 34));
        themeToggleBtn.addActionListener(e -> {
            String targetCard = activeCard.isEmpty() ? getDefaultCard() : activeCard;
            String savedPrevCard = previousCard;
            String savedComplaintId = currentDetailsComplaintId;

            UITheme.toggleMode();
            buildLayout();
            previousCard = savedPrevCard;
            currentDetailsComplaintId = savedComplaintId;

            refreshAllRolePanels();
            if (submitComplaintPanel != null) {
                submitComplaintPanel.refreshCategories();
            }
            if ("DETAILS".equals(targetCard) && currentDetailsComplaintId != null) {
                detailsPanel.loadComplaint(currentDetailsComplaintId);
            }
            navigateTo(targetCard);
            revalidate();
            repaint();
        });

        ModernButton passBtn = new ModernButton("Change Password", ModernButton.Variant.SECONDARY);
        passBtn.setFont(UITheme.FONT_SMALL);
        passBtn.setPreferredSize(new Dimension(134, 34));
        passBtn.addActionListener(e -> {
            ChangePasswordDialog dlg = new ChangePasswordDialog(this, authService, false);
            dlg.setVisible(true);
        });

        userBox.add(userText);
        userBox.add(themeToggleBtn);
        userBox.add(passBtn);
        topBar.add(userBox, BorderLayout.EAST);

        rightArea.add(topBar, BorderLayout.NORTH);
        rightArea.add(contentPanel, BorderLayout.CENTER);
        root.add(rightArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void registerPage(JPanel navList, final String key, String navLabel, String pageTitle,
                              String pageSub, SidebarNavItem.IconType icon, JPanel panel) {
        SidebarNavItem item = new SidebarNavItem(navLabel, icon);
        item.addActionListener(e -> {
            if ("CITIZEN_SUBMIT".equals(key)) {
                openNewComplaintForm();
            } else {
                navigateTo(key);
            }
        });
        navButtons.put(key, item);
        pageTitles.put(key, pageTitle);
        pageSubtitles.put(key, pageSub);
        navList.add(item);
        navList.add(Box.createVerticalStrut(4));
        contentPanel.add(panel, key);
    }

    private void openNewComplaintForm() {
        if (submitComplaintPanel != null) {
            submitComplaintPanel.startNewComplaintMode();
        }
        navigateTo("CITIZEN_SUBMIT");
    }

    private void openEditComplaint(Complaint complaint) {
        if (submitComplaintPanel != null && complaint != null) {
            submitComplaintPanel.startEditComplaintMode(complaint);
            navigateTo("CITIZEN_SUBMIT");
            topTitleLabel.setText("Edit Complaint " + complaint.getId());
            topSubLabel.setText("Modify your complaint details or attached evidence before resolution.");
        }
    }

    private String getDefaultCard() {
        switch (currentUser.getRole()) {
            case CITIZEN: return "CITIZEN_DASH";
            case OFFICER: return "OFFICER_DASH";
            case ADMIN: return "ADMIN_DASH";
            default: return "CITIZEN_DASH";
        }
    }

    private void showInitialScreen() {
        refreshAllRolePanels();
        navigateTo(getDefaultCard());
    }

    private void navigateTo(String cardKey) {
        if (!"DETAILS".equals(activeCard) && !activeCard.isEmpty()) {
            previousCard = activeCard;
        }
        activeCard = cardKey;
        for (Map.Entry<String, SidebarNavItem> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardKey));
        }
        topTitleLabel.setText(pageTitles.getOrDefault(cardKey, "Civic Sphere"));
        topSubLabel.setText(pageSubtitles.getOrDefault(cardKey, ""));

        if ("CITIZEN_SUBMIT".equals(cardKey) && submitComplaintPanel != null) {
            submitComplaintPanel.refreshCategories();
        } else {
            refreshAllRolePanels();
        }
        cardLayout.show(contentPanel, cardKey);
    }

    private void openComplaintDetails(String complaintId) {
        this.currentDetailsComplaintId = complaintId;
        detailsPanel.loadComplaint(complaintId);
        navigateTo("DETAILS");
    }

    private void refreshAllRolePanels() {
        if (citizenDashboard != null) citizenDashboard.refreshData();
        if (myComplaintsPanel != null) myComplaintsPanel.refreshData();
        if (officerDashboard != null) officerDashboard.refreshData();
        if (officerHistoryPanel != null) officerHistoryPanel.refreshData();
        if (adminDashboard != null) adminDashboard.refreshData();
        if (adminComplaintsPanel != null) adminComplaintsPanel.refreshData();
        if (adminUsersPanel != null) adminUsersPanel.refreshData();
        if (adminCategoriesPanel != null) adminCategoriesPanel.refreshData();
    }

    private void handleLogout() {
        if (!Dialogs.confirm(this, "Log Out", "Are you sure you want to log out of Civic Sphere?")) {
            return;
        }
        authService.logout();
        new LoginFrame(authService, userService, categoryService, complaintService).setVisible(true);
        dispose();
    }
}
