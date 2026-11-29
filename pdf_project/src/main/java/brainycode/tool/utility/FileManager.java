package brainycode.tool.utility;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileManager {

    public static Path extractSearchFolder(String[] args) {
        if (args.length > 0) {
            return Paths.get(args[0]);
        }
        return null;
    }

    public static boolean validatedFilePath(String filePath){
        File file = new File(filePath);
        return file.exists() && file.isDirectory();
    }
}
