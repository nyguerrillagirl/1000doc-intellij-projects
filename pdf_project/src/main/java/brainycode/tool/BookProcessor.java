package brainycode.tool;

import java.nio.file.Path;

public interface BookProcessor {
    String extractText(Path filePath) throws Exception;
}
