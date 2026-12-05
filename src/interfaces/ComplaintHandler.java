package interfaces;

import exceptions.DataStorageException;
import exceptions.EmptyInputException;
import exceptions.InvalidStatusTransitionException;
import exceptions.UnauthorizedActionException;
import java.util.List;
import model.Complaint;

public interface ComplaintHandler {
    List<Complaint> getAssignedComplaints() throws UnauthorizedActionException;

    void startComplaintProgress(String complaintId, String progressNote)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException;

    void addProgressNote(String complaintId, String progressNote)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException;

    void resolveComplaint(String complaintId, String resolutionNotes)
            throws UnauthorizedActionException, EmptyInputException, InvalidStatusTransitionException, DataStorageException;
}
