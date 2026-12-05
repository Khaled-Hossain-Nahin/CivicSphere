package interfaces;

import exceptions.DataStorageException;
import java.util.ArrayList;
import java.util.List;
import model.Category;
import model.Complaint;
import model.User;

public interface DataStore {
    void ensureDataDirectory() throws DataStorageException;
    ArrayList<User> loadUsers() throws DataStorageException;
    void saveUsers(List<User> users) throws DataStorageException;
    ArrayList<Complaint> loadComplaints() throws DataStorageException;
    void saveComplaints(List<Complaint> complaints) throws DataStorageException;
    ArrayList<Category> loadCategories() throws DataStorageException;
    void saveCategories(List<Category> categories) throws DataStorageException;
}
