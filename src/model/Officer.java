package model;

public class Officer extends User {
    private static final long serialVersionUID = 1L;

    private String department;

    public Officer(String id, String fullName, String email, String passwordHash, String passwordSalt) {
        this(id, fullName, email, passwordHash, passwordSalt, "General Field Operations");
    }

    public Officer(String id, String fullName, String email, String passwordHash, String passwordSalt, String department) {
        super(id, fullName, email, passwordHash, passwordSalt);
        this.department = (department == null || department.trim().isEmpty())
                ? "General Field Operations"
                : department.trim();
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department != null && !department.trim().isEmpty()) {
            this.department = department.trim();
        }
    }

    @Override
    public Role getRole() {
        return Role.OFFICER;
    }

    @Override
    public String getDashboardTitle() {
        return "Officer Operations Dashboard";
    }

    @Override
    public String getRoleDescription() {
        return "Manage assigned community complaints, log field progress, and record resolutions.";
    }

    @Override
    public String toString() {
        return getFullName() + " [" + department + "]";
    }
}
