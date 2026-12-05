package model;

public enum ComplaintStatus {
    PENDING("Pending"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    private final String displayName;

    ComplaintStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Enforces the valid workflow: PENDING -> ASSIGNED -> IN_PROGRESS -> RESOLVED.
     */
    public boolean canTransitionTo(ComplaintStatus target) {
        if (target == null) {
            return false;
        }
        switch (this) {
            case PENDING:
                return target == ASSIGNED;
            case ASSIGNED:
                return target == IN_PROGRESS;
            case IN_PROGRESS:
                return target == RESOLVED;
            case RESOLVED:
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
