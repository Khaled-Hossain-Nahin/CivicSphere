package service;

import exceptions.DataStorageException;
import exceptions.EmptyInputException;
import exceptions.InvalidStatusTransitionException;
import exceptions.UnauthorizedActionException;
import interfaces.ComplaintHandler;
import interfaces.ComplaintManageable;
import interfaces.DataStore;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import model.Admin;
import model.Category;
import model.Citizen;
import model.Complaint;
import model.ComplaintStatus;
import model.Officer;
import model.Role;
import model.User;
import util.IDGenerator;
import util.MediaStorageUtil;
import util.Session;
import util.Validator;

public class ComplaintService implements ComplaintManageable, ComplaintHandler {
    private final DataStore dataStore;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ArrayList<Complaint> complaints;
    private final HashMap<String, Complaint> complaintsById;

    public ComplaintService(DataStore dataStore, UserService userService, CategoryService categoryService)
            throws DataStorageException {
        this.dataStore = dataStore;
        this.userService = userService;
        this.categoryService = categoryService;
        this.complaints = new ArrayList<Complaint>();
        this.complaintsById = new HashMap<String, Complaint>();
        reload();
    }

    public final void reload() throws DataStorageException {
        ArrayList<Complaint> loaded = dataStore.loadComplaints();
        complaints.clear();
        complaintsById.clear();
        for (Complaint c : loaded) {
            complaints.add(c);
            complaintsById.put(c.getId(), c);
        }
    }

    public Complaint submitComplaint(String categoryId, String location, String description)
            throws UnauthorizedActionException, EmptyInputException, DataStorageException {
        return submitComplaint(categoryId, location, description, null);
    }

    public Complaint submitComplaint(String categoryId, String location, String description, List<File> mediaFiles)
            throws UnauthorizedActionException, EmptyInputException, DataStorageException {
        User current = Session.requireRole(Role.CITIZEN);
        Citizen citizen = (Citizen) current;

        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new EmptyInputException("Please select a complaint category.");
        }
        Category category = categoryService.findById(categoryId);
        if (category == null || !category.isActive()) {
            throw new IllegalArgumentException("Selected category is invalid or inactive.");
        }

        String validLocation = Validator.requireNonEmpty(location, "Location");
        Validator.validateMaxLength(validLocation, Validator.MAX_LOCATION_LENGTH, "Location");

        String validDescription = Validator.requireNonEmpty(description, "Description");
        Validator.validateMaxLength(validDescription, Validator.MAX_DESCRIPTION_LENGTH, "Description");

        String complaintId = IDGenerator.generateComplaintId();
        List<String> storedAttachments = MediaStorageUtil.storeAttachments(complaintId, mediaFiles);

        Complaint complaint = new Complaint(
                complaintId,
                citizen.getId(),
                category.getId(),
                validLocation,
                validDescription,
                storedAttachments,
                citizen
        );

        complaints.add(complaint);
        complaintsById.put(complaint.getId(), complaint);
        dataStore.saveComplaints(complaints);
        return complaint;
    }

    public void updateComplaintByCitizen(String complaintId, String categoryId, String location,
                                         String description, List<File> mediaFiles)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException {
        User current = Session.requireRole(Role.CITIZEN);
        Citizen citizen = (Citizen) current;

        Complaint complaint = complaintsById.get(complaintId);
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint not found.");
        }
        if (!complaint.getCitizenId().equals(citizen.getId())) {
            throw new UnauthorizedActionException("Access denied. You can only edit your own complaints.");
        }
        if (complaint.getStatus() == ComplaintStatus.RESOLVED) {
            throw new InvalidStatusTransitionException("Resolved complaints cannot be edited.");
        }
        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new EmptyInputException("Please select a complaint category.");
        }
        Category category = categoryService.findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Selected category is invalid.");
        }
        if (!category.isActive() && !category.getId().equals(complaint.getCategoryId())) {
            throw new IllegalArgumentException("Selected category is inactive.");
        }

        String validLocation = Validator.requireNonEmpty(location, "Location");
        Validator.validateMaxLength(validLocation, Validator.MAX_LOCATION_LENGTH, "Location");

        String validDescription = Validator.requireNonEmpty(description, "Description");
        Validator.validateMaxLength(validDescription, Validator.MAX_DESCRIPTION_LENGTH, "Description");

        List<String> storedAttachments = MediaStorageUtil.storeAttachments(complaint.getId(), mediaFiles);
        complaint.editDetails(category.getId(), validLocation, validDescription, storedAttachments, citizen);
        dataStore.saveComplaints(complaints);
    }

    public List<Complaint> getComplaintsForCitizen() throws UnauthorizedActionException {
        User current = Session.requireRole(Role.CITIZEN);
        ArrayList<Complaint> own = new ArrayList<Complaint>();
        for (Complaint c : complaints) {
            if (c.getCitizenId().equals(current.getId())) {
                own.add(c);
            }
        }
        own.sort(Comparator.comparing(Complaint::getCreatedAt).reversed());
        return own;
    }

    @Override
    public List<Complaint> getAssignedComplaints() throws UnauthorizedActionException {
        User current = Session.requireRole(Role.OFFICER);
        ArrayList<Complaint> assigned = new ArrayList<Complaint>();
        for (Complaint c : complaints) {
            if (current.getId().equals(c.getAssignedOfficerId())) {
                assigned.add(c);
            }
        }
        assigned.sort(Comparator.comparing(Complaint::getUpdatedAt).reversed());
        return assigned;
    }

    @Override
    public List<Complaint> getAllComplaints() throws UnauthorizedActionException {
        Session.requireRole(Role.ADMIN);
        ArrayList<Complaint> all = new ArrayList<Complaint>(complaints);
        all.sort(Comparator.comparing(Complaint::getCreatedAt).reversed());
        return all;
    }

    public Complaint getComplaintById(String complaintId) throws UnauthorizedActionException {
        User current = Session.requireLoggedIn();
        Complaint complaint = complaintsById.get(complaintId);
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint not found: " + complaintId);
        }
        if (current.getRole() == Role.CITIZEN && !complaint.getCitizenId().equals(current.getId())) {
            throw new UnauthorizedActionException("Access denied. You can only view your own complaints.");
        }
        if (current.getRole() == Role.OFFICER && !current.getId().equals(complaint.getAssignedOfficerId())) {
            throw new UnauthorizedActionException("Access denied. This complaint is not assigned to you.");
        }
        return complaint;
    }

    @Override
    public void assignOfficer(String complaintId, String officerId, String note)
            throws UnauthorizedActionException, InvalidStatusTransitionException, DataStorageException {
        Admin admin = (Admin) Session.requireRole(Role.ADMIN);
        Complaint complaint = complaintsById.get(complaintId);
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint not found.");
        }
        User target = userService.findById(officerId);
        if (!(target instanceof Officer)) {
            throw new IllegalArgumentException("Selected user is not a valid officer.");
        }
        Officer officer = (Officer) target;
        if (!officer.isActive()) {
            throw new IllegalArgumentException("Cannot assign a complaint to an inactive officer.");
        }
        complaint.assignOfficer(officer, admin, note);
        dataStore.saveComplaints(complaints);
    }

    @Override
    public void startComplaintProgress(String complaintId, String progressNote)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException {
        Officer officer = (Officer) Session.requireRole(Role.OFFICER);
        Complaint complaint = getOwnedOfficerComplaint(complaintId, officer);
        String validNote = Validator.requireNonEmpty(progressNote, "Progress note");
        complaint.startProgress(officer, validNote);
        dataStore.saveComplaints(complaints);
    }

    @Override
    public void addProgressNote(String complaintId, String progressNote)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException {
        Officer officer = (Officer) Session.requireRole(Role.OFFICER);
        Complaint complaint = getOwnedOfficerComplaint(complaintId, officer);
        String validNote = Validator.requireNonEmpty(progressNote, "Progress note");
        complaint.addProgressUpdate(officer, validNote);
        dataStore.saveComplaints(complaints);
    }

    @Override
    public void resolveComplaint(String complaintId, String resolutionNotes)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException {
        Officer officer = (Officer) Session.requireRole(Role.OFFICER);
        Complaint complaint = getOwnedOfficerComplaint(complaintId, officer);
        String validNotes = Validator.requireNonEmpty(resolutionNotes, "Resolution notes");
        complaint.markResolved(officer, validNotes);
        dataStore.saveComplaints(complaints);
    }

    private Complaint getOwnedOfficerComplaint(String complaintId, Officer officer) throws UnauthorizedActionException {
        Complaint complaint = complaintsById.get(complaintId);
        if (complaint == null) {
            throw new IllegalArgumentException("Complaint not found.");
        }
        if (!officer.getId().equals(complaint.getAssignedOfficerId())) {
            throw new UnauthorizedActionException("Only the assigned officer can update this complaint.");
        }
        return complaint;
    }

    public List<Complaint> filterComplaints(List<Complaint> source, String query, ComplaintStatus status, String categoryId) {
        return filterComplaints(source, query, status, categoryId, null);
    }

    public List<Complaint> filterComplaints(List<Complaint> source, String query, ComplaintStatus status,
                                            String categoryId, String officerId) {
        String q = query == null ? "" : query.trim().toLowerCase();
        ArrayList<Complaint> filtered = new ArrayList<Complaint>();
        for (Complaint c : source) {
            if (status != null && c.getStatus() != status) {
                continue;
            }
            if (categoryId != null && !categoryId.isEmpty() && !categoryId.equals(c.getCategoryId())) {
                continue;
            }
            if (officerId != null && !officerId.isEmpty()) {
                if ("UNASSIGNED".equals(officerId)) {
                    if (c.getAssignedOfficerId() != null) {
                        continue;
                    }
                } else if (!officerId.equals(c.getAssignedOfficerId())) {
                    continue;
                }
            }
            if (!q.isEmpty()) {
                String catName = categoryService.getCategoryNameById(c.getCategoryId()).toLowerCase();
                boolean matches = c.getId().toLowerCase().contains(q)
                        || c.getLocation().toLowerCase().contains(q)
                        || c.getDescription().toLowerCase().contains(q)
                        || catName.contains(q);
                if (!matches) {
                    continue;
                }
            }
            filtered.add(c);
        }
        return filtered;
    }

    @Override
    public HashMap<ComplaintStatus, Integer> getStatusStatistics() throws UnauthorizedActionException {
        Session.requireRole(Role.ADMIN);
        return computeStatusMap(complaints);
    }

    @Override
    public HashMap<String, Integer> getCategoryStatistics() throws UnauthorizedActionException {
        Session.requireRole(Role.ADMIN);
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        for (Category cat : categoryService.getAllCategories()) {
            map.put(cat.getName(), 0);
        }
        for (Complaint c : complaints) {
            String name = categoryService.getCategoryNameById(c.getCategoryId());
            map.put(name, map.getOrDefault(name, 0) + 1);
        }
        return map;
    }

    public HashMap<ComplaintStatus, Integer> getCitizenStatistics() throws UnauthorizedActionException {
        return computeStatusMap(getComplaintsForCitizen());
    }

    public HashMap<ComplaintStatus, Integer> getOfficerStatistics() throws UnauthorizedActionException {
        return computeStatusMap(getAssignedComplaints());
    }

    private HashMap<ComplaintStatus, Integer> computeStatusMap(List<Complaint> list) {
        HashMap<ComplaintStatus, Integer> map = new HashMap<ComplaintStatus, Integer>();
        for (ComplaintStatus s : ComplaintStatus.values()) {
            map.put(s, 0);
        }
        for (Complaint c : list) {
            map.put(c.getStatus(), map.getOrDefault(c.getStatus(), 0) + 1);
        }
        return map;
    }
}
