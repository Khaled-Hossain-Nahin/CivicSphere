package interfaces;

import exceptions.DataStorageException;
import exceptions.InvalidStatusTransitionException;
import exceptions.UnauthorizedActionException;
import java.util.HashMap;
import java.util.List;
import model.Complaint;
import model.ComplaintStatus;

public interface ComplaintManageable {
    List<Complaint> getAllComplaints() throws UnauthorizedActionException;

    void assignOfficer(String complaintId, String officerId, String note)
            throws UnauthorizedActionException, InvalidStatusTransitionException, DataStorageException;

    HashMap<ComplaintStatus, Integer> getStatusStatistics() throws UnauthorizedActionException;

    HashMap<String, Integer> getCategoryStatistics() throws UnauthorizedActionException;
}
