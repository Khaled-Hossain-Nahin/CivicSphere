package service;

import exceptions.DataStorageException;
import exceptions.DuplicateUserException;
import exceptions.EmptyInputException;
import exceptions.UnauthorizedActionException;
import interfaces.DataStore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import model.Admin;
import model.Officer;
import model.Role;
import model.User;
import util.IDGenerator;
import util.PasswordUtil;
import util.Session;
import util.Validator;

public class UserService {
    private final DataStore dataStore;
    private final ArrayList<User> users;
    private final HashMap<String, User> usersById;

    public UserService(DataStore dataStore) throws DataStorageException {
        this.dataStore = dataStore;
        this.users = new ArrayList<User>();
        this.usersById = new HashMap<String, User>();
        reload();
    }

    public final void reload() throws DataStorageException {
        ArrayList<User> loaded = dataStore.loadUsers();
        users.clear();
        usersById.clear();
        for (User u : loaded) {
            users.add(u);
            usersById.put(u.getId(), u);
        }
    }

    public boolean emailExists(String email) {
        if (email == null) {
            return false;
        }
        String normalized = email.trim().toLowerCase();
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(normalized)) {
                return true;
            }
        }
        return false;
    }

    public User findById(String userId) {
        return userId == null ? null : usersById.get(userId);
    }

    public String getUserNameById(String userId) {
        User u = findById(userId);
        return u != null ? u.getFullName() : "Unassigned";
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        String normalized = email.trim().toLowerCase();
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(normalized)) {
                return u;
            }
        }
        return null;
    }

    public boolean hasAnyAdmin() {
        for (User u : users) {
            if (u instanceof Admin) {
                return true;
            }
        }
        return false;
    }

    void addUserAndSave(User user) throws DataStorageException {
        users.add(user);
        usersById.put(user.getId(), user);
        dataStore.saveUsers(users);
    }

    void persistUsers() throws DataStorageException {
        dataStore.saveUsers(users);
    }

    public Officer createOfficer(String fullName, String email, String department, char[] password)
            throws UnauthorizedActionException, EmptyInputException, DuplicateUserException, DataStorageException {
        Session.requireRole(Role.ADMIN);
        String validName = Validator.requireNonEmpty(fullName, "Full name");
        String validEmail = Validator.validateEmail(email);
        Validator.validatePassword(password);

        if (emailExists(validEmail)) {
            throw new DuplicateUserException("An account with email '" + validEmail + "' already exists.");
        }

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        PasswordUtil.clearChars(password);

        String officerId = IDGenerator.generateNextOfficerId(users);
        Officer officer = new Officer(officerId, validName, validEmail, hash, salt, department);
        addUserAndSave(officer);
        return officer;
    }

    public List<User> getAllUsers() throws UnauthorizedActionException {
        Session.requireRole(Role.ADMIN);
        ArrayList<User> copy = new ArrayList<User>(users);
        copy.sort(Comparator.comparing(User::getRegisteredAt).reversed());
        return copy;
    }

    public List<User> getUsersByRole(Role role) throws UnauthorizedActionException {
        Session.requireRole(Role.ADMIN);
        ArrayList<User> result = new ArrayList<User>();
        for (User u : users) {
            if (u.getRole() == role) {
                result.add(u);
            }
        }
        result.sort(Comparator.comparing(User::getId));
        return result;
    }

    public List<Officer> getActiveOfficers() throws UnauthorizedActionException {
        Session.requireRole(Role.ADMIN);
        ArrayList<Officer> activeOfficers = new ArrayList<Officer>();
        for (User u : users) {
            if (u instanceof Officer && u.isActive()) {
                activeOfficers.add((Officer) u);
            }
        }
        activeOfficers.sort(Comparator.comparing(User::getId));
        return activeOfficers;
    }

    public void updateUser(String userId, String fullName, String email, String department)
            throws UnauthorizedActionException, EmptyInputException, DuplicateUserException, DataStorageException {
        Session.requireRole(Role.ADMIN);
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        String validName = Validator.requireNonEmpty(fullName, "Full name");
        String validEmail = Validator.validateEmail(email);

        User existingWithEmail = findByEmail(validEmail);
        if (existingWithEmail != null && !existingWithEmail.getId().equals(user.getId())) {
            throw new DuplicateUserException("Another account already uses the email '" + validEmail + "'.");
        }

        user.setFullName(validName);
        user.setEmail(validEmail);
        if (user instanceof Officer && department != null && !department.trim().isEmpty()) {
            ((Officer) user).setDepartment(department);
        }
        persistUsers();
    }

    public void setUserActive(String targetUserId, boolean active)
            throws UnauthorizedActionException, DataStorageException {
        User currentAdmin = Session.requireRole(Role.ADMIN);
        if (!active && currentAdmin.getId().equals(targetUserId)) {
            throw new UnauthorizedActionException("Administrators cannot deactivate their own account.");
        }
        User target = findById(targetUserId);
        if (target == null) {
            throw new IllegalArgumentException("User not found.");
        }
        target.setActive(active);
        persistUsers();
    }

    public int countByRole(Role role, boolean activeOnly) {
        int count = 0;
        for (User u : users) {
            if (u.getRole() == role && (!activeOnly || u.isActive())) {
                count++;
            }
        }
        return count;
    }
}