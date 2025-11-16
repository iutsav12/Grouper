import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;

public class Grouper {

    // Your exact Downloads folder
    private static final Path DOWNLOADS_FOLDER =
            Paths.get("C:\\Users\\utsav\\Downloads");

    private static final Map<String, String> EXTENSION_MAP = new HashMap<>();

    static {
        // Images
        EXTENSION_MAP.put(".jpg", "Photos");
        EXTENSION_MAP.put(".jpeg", "Photos");
        EXTENSION_MAP.put(".png", "Photos");
        EXTENSION_MAP.put(".gif", "Photos");

        // Music
        EXTENSION_MAP.put(".mp3", "Music");
        EXTENSION_MAP.put(".wav", "Music");
        EXTENSION_MAP.put(".flac", "Music");

        // Videos
        EXTENSION_MAP.put(".mp4", "Videos");
        EXTENSION_MAP.put(".mkv", "Videos");
        EXTENSION_MAP.put(".avi", "Videos");

        // Documents / PDFs
        EXTENSION_MAP.put(".pdf", "PDFs");      // change to "Documents" if you prefer
        EXTENSION_MAP.put(".doc", "Documents");
        EXTENSION_MAP.put(".docx", "Documents");
        EXTENSION_MAP.put(".ppt", "Documents");
        EXTENSION_MAP.put(".pptx", "Documents");
        EXTENSION_MAP.put(".xls", "Documents");
        EXTENSION_MAP.put(".xlsx", "Documents");

        // Archives
        EXTENSION_MAP.put(".zip", "Archives");
        EXTENSION_MAP.put(".rar", "Archives");
        EXTENSION_MAP.put(".7z", "Archives");

        // Applications
        EXTENSION_MAP.put(".exe", "Applications");
        EXTENSION_MAP.put(".msi", "Applications");
        EXTENSION_MAP.put(".apk", "Applications");
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        if (!Files.isDirectory(DOWNLOADS_FOLDER)) {
            System.err.println("Downloads folder does not exist: " + DOWNLOADS_FOLDER);
            return;
        }

        // 1) Organize files already in Downloads
        organizeExistingFiles();

        // 2) Watch for new files
        WatchService watchService = FileSystems.getDefault().newWatchService();
        DOWNLOADS_FOLDER.register(watchService, ENTRY_CREATE);

        System.out.println("Watching: " + DOWNLOADS_FOLDER.toAbsolutePath());

        while (true) {
            WatchKey key = watchService.take(); // blocks until event
            for (WatchEvent<?> event : key.pollEvents()) {

                WatchEvent.Kind<?> kind = event.kind();

                if (kind == ENTRY_CREATE) {
                    Path fileName = (Path) event.context();
                    Path fullPath = DOWNLOADS_FOLDER.resolve(fileName);

                    // handle in separate thread so we don't block watcher
                    new Thread(() -> handleNewFile(fullPath)).start();
                }
            }

            boolean valid = key.reset();
            if (!valid) {
                System.out.println("WatchKey no longer valid. Exiting.");
                break;
            }
        }
    }

    // Organize everything that is already in Downloads
    private static void organizeExistingFiles() {
        System.out.println("Organizing existing files in: " + DOWNLOADS_FOLDER.toAbsolutePath());
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(DOWNLOADS_FOLDER)) {
            for (Path entry : stream) {
                if (Files.isRegularFile(entry)) {
                    handleNewFile(entry);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to organize existing files: " + e.getMessage());
        }
    }

    private static void handleNewFile(Path file) {
        try {
            // For fresh downloads, give browser time to finish writing
            Thread.sleep(2000);

            if (!Files.exists(file)) return; // file disappeared
            if (Files.isDirectory(file)) return; // ignore folders

            String fileName = file.getFileName().toString();

            // Ignore temp download extensions like Chrome's .crdownload
            if (fileName.endsWith(".crdownload") || fileName.endsWith(".tmp")) {
                return;
            }

            String ext = getExtension(fileName).toLowerCase();
            if (!EXTENSION_MAP.containsKey(ext)) {
                // Unknown extension: do nothing
                return;
            }

            String folderName = EXTENSION_MAP.get(ext);
            Path targetDir = DOWNLOADS_FOLDER.resolve(folderName);
            Files.createDirectories(targetDir); // create if not exist

            Path targetPath = targetDir.resolve(fileName);

            // Handle existing file with same name
            if (Files.exists(targetPath)) {
                targetPath = getUniquePath(targetDir, fileName);
            }

            Files.move(file, targetPath, StandardCopyOption.ATOMIC_MOVE);
            System.out.println("Moved: " + file + " -> " + targetPath);
        } catch (Exception e) {
            System.err.println("Failed to move file " + file + ": " + e.getMessage());
        }
    }

    private static String getExtension(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return (idx == -1) ? "" : fileName.substring(idx);
    }

    private static Path getUniquePath(Path dir, String originalName) throws IOException {
        String name = originalName;
        String base;
        String ext;

        int dotIndex = name.lastIndexOf('.');
        if (dotIndex == -1) {
            base = name;
            ext = "";
        } else {
            base = name.substring(0, dotIndex);
            ext = name.substring(dotIndex);
        }

        int counter = 1;
        Path candidate;
        while (true) {
            candidate = dir.resolve(base + "_" + counter + ext);
            if (!Files.exists(candidate)) {
                return candidate;
            }
            counter++;
        }
    }
}
