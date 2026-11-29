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
}
