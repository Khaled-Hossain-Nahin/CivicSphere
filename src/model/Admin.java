package model;

public class Admin extends User {
    private static final long serialVersionUID = 1L;

    public Admin(String id, String fullName, String email, String passwordHash, String passwordSalt) {
        super(id, fullName, email, passwordHash, passwordSalt);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public String getDashboardTitle() {
        return "Administration Control Panel";
    }

    @Override
    public String getRoleDescription() {
        return "Oversee community reports, assign officers, manage accounts, and configure categories.";
    }
}
