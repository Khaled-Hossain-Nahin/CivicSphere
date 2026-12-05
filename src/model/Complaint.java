package model;

import exceptions.InvalidStatusTransitionException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Complaint implements Serializable {
    private static final long serialVersionUID = 2L;

    private final String id;
    private final String citizenId;
    private String categoryId;
    private String description;
    private String location;
    private ComplaintStatus status;
    private String assignedOfficerId;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime resolvedAt;
    private String resolutionNotes;
    private ArrayList<String> attachmentPaths;
    private final ArrayList<ComplaintHistoryEntry> history;

    public Complaint(String id, String citizenId, String categoryId, String location, String description, User citizen) {
        this(id, citizenId, categoryId, location, description, null, citizen);
    }

    public Complaint(String id, String citizenId, String categoryId, String location, String description,
                     List<String> attachmentPaths, User citizen) {
        this.id = id;
        this.citizenId = citizenId;
        this.categoryId = categoryId;
        this.location = location.trim();
        this.description = description.trim();
        this.status = ComplaintStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.attachmentPaths = new ArrayList<String>();
        if (attachmentPaths != null) {
            this.attachmentPaths.addAll(attachmentPaths);
        }
        this.history = new ArrayList<ComplaintHistoryEntry>();
        String attachNote = this.attachmentPaths.isEmpty()
                ? "Complaint submitted by citizen."
                : "Complaint submitted by citizen with " + this.attachmentPaths.size() + " media attachment(s).";
        this.history.add(new ComplaintHistoryEntry(
                ComplaintStatus.PENDING,
                citizen.getId(),
                citizen.getFullName(),
                citizen.getRole(),
                attachNote
        ));
    }

    /**
     * Allows a citizen to edit their complaint before it is resolved.
     */
    public void editDetails(String newCategoryId, String newLocation, String newDescription,
                            List<String> updatedAttachments, Citizen citizen) throws InvalidStatusTransitionException {
        if (this.status == ComplaintStatus.RESOLVED) {
            throw new InvalidStatusTransitionException("Resolved complaints cannot be edited.");
        }
        this.categoryId = newCategoryId;
        this.location = newLocation.trim();
        this.description = newDescription.trim();
        if (this.attachmentPaths == null) {
            this.attachmentPaths = new ArrayList<String>();
        }
        this.attachmentPaths.clear();
        if (updatedAttachments != null) {
            this.attachmentPaths.addAll(updatedAttachments);
        }
        this.updatedAt = LocalDateTime.now();
        this.history.add(new ComplaintHistoryEntry(
                this.status,
                citizen.getId(),
                citizen.getFullName(),
                citizen.getRole(),
                "Complaint details updated by citizen."
        ));
    }

    public void assignOfficer(Officer officer, Admin admin, String note) throws InvalidStatusTransitionException {
        if (this.status == ComplaintStatus.RESOLVED) {
            throw new InvalidStatusTransitionException("Cannot assign or reassign a complaint that is already resolved.");
        }
        boolean isReassignment = this.assignedOfficerId != null;
        this.assignedOfficerId = officer.getId();
        this.assignedAt = LocalDateTime.now();
        this.updatedAt = this.assignedAt;

        if (this.status == ComplaintStatus.PENDING) {
            this.status = ComplaintStatus.ASSIGNED;
        }

        String defaultNote = isReassignment
                ? "Complaint reassigned to officer " + officer.getFullName() + "."
                : "Complaint assigned to officer " + officer.getFullName() + ".";
        String finalNote = (note != null && !note.trim().isEmpty()) ? defaultNote + " Note: " + note.trim() : defaultNote;

        this.history.add(new ComplaintHistoryEntry(
                this.status,
                admin.getId(),
                admin.getFullName(),
                admin.getRole(),
                finalNote
        ));
    }

    public void startProgress(Officer officer, String progressNote) throws InvalidStatusTransitionException {
        if (!this.status.canTransitionTo(ComplaintStatus.IN_PROGRESS)) {
            throw new InvalidStatusTransitionException(
                    "Cannot move complaint from " + this.status.getDisplayName() + " to In Progress.");
        }
        this.status = ComplaintStatus.IN_PROGRESS;
        this.updatedAt = LocalDateTime.now();
        this.history.add(new ComplaintHistoryEntry(
                ComplaintStatus.IN_PROGRESS,
                officer.getId(),
                officer.getFullName(),
                officer.getRole(),
                progressNote.trim()
        ));
    }

    public void addProgressUpdate(Officer officer, String progressNote) throws InvalidStatusTransitionException {
        if (this.status != ComplaintStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException(
                    "Progress updates can only be added while a complaint is In Progress.");
        }
        this.updatedAt = LocalDateTime.now();
        this.history.add(new ComplaintHistoryEntry(
                ComplaintStatus.IN_PROGRESS,
                officer.getId(),
                officer.getFullName(),
                officer.getRole(),
                progressNote.trim()
        ));
    }

    public void markResolved(Officer officer, String resolutionNotes) throws InvalidStatusTransitionException {
        if (!this.status.canTransitionTo(ComplaintStatus.RESOLVED)) {
            throw new InvalidStatusTransitionException(
                    "Cannot resolve complaint from status " + this.status.getDisplayName()
                            + ". Complaint must be In Progress first.");
        }
        if (resolutionNotes == null || resolutionNotes.trim().isEmpty()) {
            throw new InvalidStatusTransitionException("Resolution notes are required before marking a complaint as resolved.");
        }
        this.status = ComplaintStatus.RESOLVED;
        this.resolutionNotes = resolutionNotes.trim();
        this.resolvedAt = LocalDateTime.now();
        this.updatedAt = this.resolvedAt;
        this.history.add(new ComplaintHistoryEntry(
                ComplaintStatus.RESOLVED,
                officer.getId(),
                officer.getFullName(),
                officer.getRole(),
                "Resolved: " + this.resolutionNotes
        ));
    }

    public String getId() { return id; }
    public String getCitizenId() { return citizenId; }
    public String getCategoryId() { return categoryId; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public ComplaintStatus getStatus() { return status; }
    public String getAssignedOfficerId() { return assignedOfficerId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getResolutionNotes() { return resolutionNotes; }

    public List<String> getAttachmentPaths() {
        if (attachmentPaths == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(attachmentPaths);
    }

    public List<ComplaintHistoryEntry> getHistory() {
        return Collections.unmodifiableList(history);
    }
}
