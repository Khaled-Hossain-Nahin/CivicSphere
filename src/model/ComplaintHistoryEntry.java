package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ComplaintHistoryEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDateTime timestamp;
    private final ComplaintStatus status;
    private final String actorUserId;
    private final String actorName;
    private final Role actorRole;
    private final String note;

    public ComplaintHistoryEntry(ComplaintStatus status, String actorUserId, String actorName, Role actorRole, String note) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.actorUserId = actorUserId;
        this.actorName = actorName;
        this.actorRole = actorRole;
        this.note = note == null ? "" : note.trim();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public String getActorUserId() {
        return actorUserId;
    }

    public String getActorName() {
        return actorName;
    }

    public Role getActorRole() {
        return actorRole;
    }

    public String getNote() {
        return note;
    }
}
