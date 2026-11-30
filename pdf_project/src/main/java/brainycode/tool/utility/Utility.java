package brainycode.tool.utility;

import java.nio.file.Path;
import java.util.Set;

public class Utility {
    private static final Set<String> EXTENSIONS =
            Set.of(".pdf", ".txt", ".epub", ".docx");

    public static boolean isWantedFile(Path path) {

        String fileName =
                path.getFileName()
                        .toString()
                        .toLowerCase();

        return EXTENSIONS.stream()
                .anyMatch(fileName::endsWith);
    }

    public static String determineBookType(Path path) {
        String filename =
                path.getFileName().toString().toLowerCase();

        if (filename.endsWith(".pdf")) {
            return "PDF";
        }

        if (filename.endsWith(".epub")) {
            return "EPUB";
        }

        if (filename.endsWith(".docx")) {
            return "DOCX";
        }

        if (filename.endsWith(".txt")) {
            return "TXT";
        }

        throw new IllegalArgumentException(
                "Unsupported file type: " + path);
    }
}
