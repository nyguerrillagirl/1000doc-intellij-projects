package brainycode.tool;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * Calculates the number of books we will be indexing
 */
public class CountNumberOfBooksToIndex {
    private static final Set<String> EXTENSIONS =
            Set.of(".pdf", ".txt", ".epub", ".docx");

    public static boolean validatedFilePath(String filePath){
        File file = new File(filePath);
        return file.exists();
    }

    public static void main(String[] args) {
       String filePath="C:\\Users\\lorra\\OneDrive\\Documents\\73_2026_D\\EBOOKS";
       if (validatedFilePath(filePath)) {
           Path root = Paths.get(filePath);
           long count = 0;
           try (var paths = Files.walk(root)) {
               count = paths
                       .filter(Files::isRegularFile)
                       .filter(CountNumberOfBooksToIndex::isWantedFile)
                       .count();

           } catch (Exception e) {
                e.printStackTrace();
           }
           System.out.println("Number of regular files: " + count);
       } else {
           System.out.println("filePath: " + filePath + " is not a valid path!");
           System.exit(0);
       }
    }

    private static boolean isWantedFile(Path path) {

        String fileName =
                path.getFileName()
                        .toString()
                        .toLowerCase();

        return EXTENSIONS.stream()
                .anyMatch(fileName::endsWith);
    }
}
