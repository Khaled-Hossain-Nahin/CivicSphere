package util;

import exceptions.DataStorageException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class MediaStorageUtil {
    private static final String ATTACHMENTS_DIR = "data/attachments";

    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<String>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    ));

    private static final Set<String> VIDEO_EXTENSIONS = new HashSet<String>(Arrays.asList(
            "mp4", "avi", "mov", "mkv", "wmv", "webm", "m4v"
    ));

    private MediaStorageUtil() {
    }

    public static String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase();
    }

    public static boolean isSupportedMedia(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        String ext = getExtension(file.getName());
        return IMAGE_EXTENSIONS.contains(ext) || VIDEO_EXTENSIONS.contains(ext);
    }

    public static boolean isImageFile(String path) {
        return IMAGE_EXTENSIONS.contains(getExtension(path));
    }

    public static boolean isVideoFile(String path) {
        return VIDEO_EXTENSIONS.contains(getExtension(path));
    }


    public static List<String> storeAttachments(String complaintId, List<File> files) throws DataStorageException {
        List<String> storedPaths = new ArrayList<String>();
        if (files == null || files.isEmpty()) {
            return storedPaths;
        }
        Path targetDir = Paths.get(ATTACHMENTS_DIR);
        try {
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }
        } catch (IOException e) {
            throw new DataStorageException("Failed to create attachments directory: " + e.getMessage(), e);
        }

        for (File file : files) {
            if (file == null) {
                continue;
            }
            String normalizedPath = file.getPath().replace('\\', '/');
            if (normalizedPath.startsWith(ATTACHMENTS_DIR + "/") && file.exists()) {
                storedPaths.add(normalizedPath);
                continue;
            }
            if (!file.exists() || !isSupportedMedia(file)) {
                throw new IllegalArgumentException("Unsupported or missing media file: " + file.getName());
            }
            String ext = getExtension(file.getName());
            String token = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            String storedName = complaintId + "_" + token + "." + ext;
            Path dest = targetDir.resolve(storedName);
            try {
                Files.copy(file.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
                storedPaths.add(ATTACHMENTS_DIR + "/" + storedName);
            } catch (IOException e) {
                throw new DataStorageException("Failed to copy attachment '" + file.getName() + "': " + e.getMessage(), e);
            }
        }
        return storedPaths;
    }
}
