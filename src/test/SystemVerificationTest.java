package test;

import exceptions.DuplicateUserException;
import exceptions.InvalidLoginException;
import exceptions.InvalidStatusTransitionException;
import exceptions.UnauthorizedActionException;
import interfaces.DataStore;
import java.io.File;
import model.Category;
import model.Citizen;
import model.Complaint;
import model.ComplaintStatus;
import model.Officer;
import service.AuthService;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import storage.FileDataStore;


public class SystemVerificationTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        String testDir = "data_test_verify";
        deleteRecursive(new File(testDir));
        DataStore store = new FileDataStore(testDir);
        store.ensureDataDirectory();
        UserService userService = new UserService(store);
        AuthService authService = new AuthService(userService);
        CategoryService categoryService = new CategoryService(store);
        ComplaintService complaintService = new ComplaintService(store, userService, categoryService);
        categoryService.initializeDefaultCategories();
        authService.initializeDefaultAdmin();

        check("Default 7 categories initialized", categoryService.getAllCategories().size() == 7);
        check("Default admin created", userService.hasAnyAdmin());

        
        Citizen c1 = authService.registerCitizen("Alice Rahman", "alice@test.local",
                "Pass@123".toCharArray(), "Pass@123".toCharArray());
        Citizen c2 = authService.registerCitizen("Bob Karim", "bob@test.local",
                "Pass@123".toCharArray(), "Pass@123".toCharArray());
        check("Citizens registered", c1 != null && c2 != null);

        boolean dupBlocked = false;
        try {
            authService.registerCitizen("Alice Dup", "alice@test.local",
                    "Pass@123".toCharArray(), "Pass@123".toCharArray());
        } catch (DuplicateUserException e) {
            dupBlocked = true;
        }
        check("Duplicate email registration blocked", dupBlocked);
        authService.login("alice@test.local", "Pass@123".toCharArray());
        Category roads = categoryService.getActiveCategories().get(0);
        Complaint cmp = complaintService.submitComplaint(roads.getId(), "Mirpur Road 10", "Large pothole blocking lane");
        check("Complaint created with PENDING status", cmp.getStatus() == ComplaintStatus.PENDING);
        authService.logout();

        authService.login("bob@test.local", "Pass@123".toCharArray());
        boolean crossAccessBlocked = false;
        try {
            complaintService.getComplaintById(cmp.getId());
        } catch (UnauthorizedActionException e) {
            crossAccessBlocked = true;
        }
        check("Citizen cannot access another citizen's complaint", crossAccessBlocked);
        authService.logout();

        authService.login("admin@community.local", "Admin@123".toCharArray());
        Officer off1 = userService.createOfficer("Officer Tariq", "tariq@community.local", "Roads", "Off@123".toCharArray());
        complaintService.assignOfficer(cmp.getId(), off1.getId(), "Inspect promptly");
        check("Complaint status is ASSIGNED", complaintService.getComplaintById(cmp.getId()).getStatus() == ComplaintStatus.ASSIGNED);
        authService.logout();

        authService.login("tariq@community.local", "Off@123".toCharArray());
        boolean skipBlocked = false;
        try {
            complaintService.resolveComplaint(cmp.getId(), "Trying to skip IN_PROGRESS");
        } catch (InvalidStatusTransitionException e) {
            skipBlocked = true;
        }
        check("Cannot skip ASSIGNED -> RESOLVED", skipBlocked);

        complaintService.startComplaintProgress(cmp.getId(), "Crew dispatched to site");
        check("Complaint moved to IN_PROGRESS", complaintService.getComplaintById(cmp.getId()).getStatus() == ComplaintStatus.IN_PROGRESS);

        complaintService.resolveComplaint(cmp.getId(), "Pothole filled and compacted");
        check("Complaint marked RESOLVED", complaintService.getComplaintById(cmp.getId()).getStatus() == ComplaintStatus.RESOLVED);
        check("History recorded 4 entries", complaintService.getComplaintById(cmp.getId()).getHistory().size() == 4);
        authService.logout();
      
        authService.login("admin@community.local", "Admin@123".toCharArray());
        userService.setUserActive(c2.getId(), false);
        authService.logout();

        boolean inactiveBlocked = false;
        try {
            authService.login("bob@test.local", "Pass@123".toCharArray());
        } catch (InvalidLoginException e) {
            inactiveBlocked = true;
        }
        check("Inactive account login blocked", inactiveBlocked);
       
        UserService reloadedUsers = new UserService(store);
        CategoryService reloadedCats = new CategoryService(store);
        ComplaintService reloadedCmps = new ComplaintService(store, reloadedUsers, reloadedCats);
        AuthService reloadedAuth = new AuthService(reloadedUsers);
        reloadedAuth.login("alice@test.local", "Pass@123".toCharArray());
        Complaint persisted = reloadedCmps.getComplaintById(cmp.getId());
        check("Persisted complaint status survived restart", persisted.getStatus() == ComplaintStatus.RESOLVED);
        check("Persisted history survived restart", persisted.getHistory().size() == 4);
        reloadedAuth.logout();

        deleteRecursive(new File(testDir));
        System.out.println("\nVerification complete: " + passed + " passed, " + failed + " failed.");
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void deleteRecursive(File f) {
        if (f.exists()) {
            if (f.isDirectory()) {
                File[] children = f.listFiles();
                if (children != null) {
                    for (File c : children) {
                        deleteRecursive(c);
                    }
                }
            }
            f.delete();
        }
    }
}
