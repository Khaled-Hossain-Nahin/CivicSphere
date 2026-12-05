package service;

import exceptions.DataStorageException;
import exceptions.DuplicateUserException;
import exceptions.EmptyInputException;
import exceptions.InvalidLoginException;
import exceptions.UnauthorizedActionException;
import java.util.Arrays;
import model.Admin;
import model.Citizen;
import model.User;
import util.IDGenerator;
import util.PasswordUtil;
import util.Session;
import util.Validator;

public class AuthService {
    public static final String DEFAULT_ADMIN_EMAIL = "admin@community.local";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";

    private final UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public void initializeDefaultAdmin() throws DataStorageException {
        if (!userService.hasAnyAdmin()) {
            char[] defaultPass = DEFAULT_ADMIN_PASSWORD.toCharArray();
            String salt = PasswordUtil.generateSalt();
            String hash = PasswordUtil.hashPassword(defaultPass, salt);
            PasswordUtil.clearChars(defaultPass);

            Admin admin = new Admin(IDGenerator.generateUserId(), "System Administrator", DEFAULT_ADMIN_EMAIL, hash, salt);
            admin.setMustChangePassword(true);
            userService.addUserAndSave(admin);
        }
    }

    public Citizen registerCitizen(String fullName, String email, char[] password, char[] confirmPassword)
            throws EmptyInputException, DuplicateUserException, DataStorageException {
        try {
            String validName = Validator.requireNonEmpty(fullName, "Full name");
            String validEmail = Validator.validateEmail(email);
            Validator.validatePassword(password);
            Validator.requireNonEmptyChars(confirmPassword, "Confirm password");

            if (!Arrays.equals(password, confirmPassword)) {
                throw new IllegalArgumentException("Password and confirmation password do not match.");
            }
            if (userService.emailExists(validEmail)) {
                throw new DuplicateUserException("An account with email '" + validEmail + "' is already registered.");
            }

            String salt = PasswordUtil.generateSalt();
            String hash = PasswordUtil.hashPassword(password, salt);

            Citizen citizen = new Citizen(IDGenerator.generateUserId(), validName, validEmail, hash, salt);
            userService.addUserAndSave(citizen);
            return citizen;
        } finally {
            PasswordUtil.clearChars(password);
            PasswordUtil.clearChars(confirmPassword);
        }
    }

    public User login(String email, char[] password) throws EmptyInputException, InvalidLoginException {
        try {
            String validEmail = Validator.validateEmail(email);
            Validator.requireNonEmptyChars(password, "Password");

            User user = userService.findByEmail(validEmail);
            if (user == null) {
                throw new InvalidLoginException("Invalid email address or password.");
            }
            if (!user.isActive()) {
                throw new InvalidLoginException("This account has been deactivated. Please contact an administrator.");
            }
            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash(), user.getPasswordSalt())) {
                throw new InvalidLoginException("Invalid email address or password.");
            }

            Session.setCurrentUser(user);
            return user;
        } finally {
            PasswordUtil.clearChars(password);
        }
    }

    public void changePassword(char[] currentPassword, char[] newPassword, char[] confirmPassword)
            throws UnauthorizedActionException, EmptyInputException, InvalidLoginException, DataStorageException {
        try {
            User user = Session.requireLoggedIn();
            Validator.requireNonEmptyChars(currentPassword, "Current password");
            Validator.validatePassword(newPassword);
            Validator.requireNonEmptyChars(confirmPassword, "Confirm new password");

            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash(), user.getPasswordSalt())) {
                throw new InvalidLoginException("Current password is incorrect.");
            }
            if (!Arrays.equals(newPassword, confirmPassword)) {
                throw new IllegalArgumentException("New password and confirmation do not match.");
            }
            if (Arrays.equals(currentPassword, newPassword)) {
                throw new IllegalArgumentException("New password must be different from your current password.");
            }

            String newSalt = PasswordUtil.generateSalt();
            String newHash = PasswordUtil.hashPassword(newPassword, newSalt);
            user.updatePassword(newHash, newSalt);
            userService.persistUsers();
        } finally {
            PasswordUtil.clearChars(currentPassword);
            PasswordUtil.clearChars(newPassword);
            PasswordUtil.clearChars(confirmPassword);
        }
    }

    public void logout() {
        Session.logout();
    }
}
