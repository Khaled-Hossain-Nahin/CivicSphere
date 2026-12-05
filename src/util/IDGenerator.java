package util;

import java.util.List;
import java.util.UUID;
import model.Officer;
import model.User;

public final class IDGenerator {
    private IDGenerator() {
    }

    public static String generateUserId() {
        return "USR-" + shortToken();
    }

    public static String generateNextOfficerId(List<User> existingUsers) {
        int max = 0;
        if (existingUsers != null) {
            for (User u : existingUsers) {
                if (u instanceof Officer) {
                    String id = u.getId();
                    if (id != null && id.startsWith("OFF-")) {
                        try {
                            int num = Integer.parseInt(id.substring(4));
                            if (num > max) {
                                max = num;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }
        return String.format("OFF-%03d", max + 1);
    }

    public static String generateComplaintId() {
        return "CMP-" + shortToken();
    }

    public static String generateCategoryId() {
        return "CAT-" + shortToken();
    }

    private static String shortToken() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
