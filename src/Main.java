import exceptions.DataStorageException;
import gui.LoginFrame;
import gui.components.Dialogs;
import interfaces.DataStore;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.AuthService;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import storage.FileDataStore;
import util.UITheme;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

           
            UITheme.setMode(UITheme.Mode.DARK);

            try {
                DataStore dataStore = new FileDataStore("data");
                dataStore.ensureDataDirectory();

                UserService userService = new UserService(dataStore);
                AuthService authService = new AuthService(userService);
                CategoryService categoryService = new CategoryService(dataStore);
                ComplaintService complaintService = new ComplaintService(dataStore, userService, categoryService);

                categoryService.initializeDefaultCategories();
                authService.initializeDefaultAdmin();

                LoginFrame loginFrame = new LoginFrame(authService, userService, categoryService, complaintService);
                loginFrame.setVisible(true);
            } catch (DataStorageException ex) {
                Dialogs.showError(null, "Storage Initialization Error",
                        "CivicSphere could not load local data files:\n" + ex.getMessage());
            }
        });
    }
}
