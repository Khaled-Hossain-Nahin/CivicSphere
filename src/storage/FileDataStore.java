package storage;

import exceptions.DataStorageException;
import interfaces.DataStore;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import model.Category;
import model.Complaint;
import model.User;

public class FileDataStore implements DataStore {
    private final Path dataDir;
    private final Path usersFile;
    private final Path complaintsFile;
    private final Path categoriesFile;

    public FileDataStore() {
        this("data");
    }

    public FileDataStore(String directoryPath) {
        this.dataDir = Paths.get(directoryPath);
        this.usersFile = dataDir.resolve("users.dat");
        this.complaintsFile = dataDir.resolve("complaints.dat");
        this.categoriesFile = dataDir.resolve("categories.dat");
    }

    @Override
    public void ensureDataDirectory() throws DataStorageException {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException e) {
            throw new DataStorageException("Unable to create local data directory: " + dataDir.toAbsolutePath(), e);
        }
    }

    @Override
    public ArrayList<User> loadUsers() throws DataStorageException {
        return readList(usersFile, User.class, "users");
    }

    @Override
    public void saveUsers(List<User> users) throws DataStorageException {
        writeList(usersFile, new ArrayList<User>(users), "users");
    }

    @Override
    public ArrayList<Complaint> loadComplaints() throws DataStorageException {
        return readList(complaintsFile, Complaint.class, "complaints");
    }

    @Override
    public void saveComplaints(List<Complaint> complaints) throws DataStorageException {
        writeList(complaintsFile, new ArrayList<Complaint>(complaints), "complaints");
    }

    @Override
    public ArrayList<Category> loadCategories() throws DataStorageException {
        return readList(categoriesFile, Category.class, "categories");
    }

    @Override
    public void saveCategories(List<Category> categories) throws DataStorageException {
        writeList(categoriesFile, new ArrayList<Category>(categories), "categories");
    }

    private <T> ArrayList<T> readList(Path filePath, Class<T> elementType, String label) throws DataStorageException {
        if (!Files.exists(filePath)) {
            return new ArrayList<T>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            Object raw = ois.readObject();
            if (!(raw instanceof List)) {
                throw new DataStorageException("Corrupted " + label + " file (" + filePath.getFileName()
                        + "): unexpected data format. File was preserved for inspection.");
            }
            List<?> list = (List<?>) raw;
            ArrayList<T> result = new ArrayList<T>();
            for (Object item : list) {
                if (!elementType.isInstance(item)) {
                    throw new DataStorageException("Corrupted " + label + " file (" + filePath.getFileName()
                            + "): incompatible record type found. File was preserved for inspection.");
                }
                result.add(elementType.cast(item));
            }
            return result;
        } catch (EOFException e) {
            throw new DataStorageException("Corrupted or truncated " + label + " file (" + filePath.getFileName()
                    + "). Please inspect or reset the data directory.", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new DataStorageException("Failed to read " + label + " data from " + filePath.getFileName()
                    + ": " + e.getMessage(), e);
        }
    }

    private synchronized <T> void writeList(Path targetFile, ArrayList<T> data, String label) throws DataStorageException {
        ensureDataDirectory();
        Path tempFile = dataDir.resolve(targetFile.getFileName().toString() + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile.toFile()))) {
            oos.writeObject(data);
            oos.flush();
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {
            }
            throw new DataStorageException("Failed to serialize " + label + " data: " + e.getMessage(), e);
        }

        try {
            try {
                Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFallback) {
                Files.move(tempFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataStorageException("Failed to commit " + label + " data to " + targetFile.getFileName(), e);
        }
    }
}
