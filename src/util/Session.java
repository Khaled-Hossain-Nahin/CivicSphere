package util;

import exceptions.UnauthorizedActionException;
import model.Role;
import model.User;

public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User requireLoggedIn() throws UnauthorizedActionException {
        if (currentUser == null) {
            throw new UnauthorizedActionException("You must be logged in to perform this action.");
        }
        return currentUser;
    }

    public static User requireRole(Role expectedRole) throws UnauthorizedActionException {
        User user = requireLoggedIn();
        if (user.getRole() != expectedRole) {
            throw new UnauthorizedActionException(
                    "Access denied. This action requires " + expectedRole.getDisplayName() + " privileges.");
        }
        return user;
    }
}
