package model;

public class Citizen extends User {
    private static final long serialVersionUID = 1L;

    public Citizen(String id, String fullName, String email, String passwordHash, String passwordSalt) {
        super(id, fullName, email, passwordHash, passwordSalt);
    }

    @Override
    public Role getRole() {
        return Role.CITIZEN;
    }

    @Override
    public String getDashboardTitle() {
        return "Citizen Dashboard";
    }

    @Override
    public String getRoleDescription() {
        return "Report local community issues and track their resolution progress.";
    }
}
