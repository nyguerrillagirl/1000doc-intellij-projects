package brainycode.tool;

import brainycode.tool.dbconfig.PropertyService;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;

public class SAITool {
    public static String MAX_BOOKS_TO_PROCESS = "MAX_BOOKS_TO_PROCESS";
    public static int DEFAULT_MAX_BOOKS_TO_PROCESS = 100;
    public static String FIND_NEW_BOOKS = "FIND_NEW_BOOKS";
    public static boolean DEFAULT_FIND_NEW_BOOKS = true;
    public static String BOOK_TYPES_TO_PROCESS = "BOOK_TYPES_TO_PROCESS";
    public static String DEFAULT_BOOK_TYPES_TO_PROCESS = "ALL";

    private static boolean validatedFilePath(String filePath){
        File file = new File(filePath);
        return file.exists() && file.isDirectory();
    }
    private static Path extractSearchFolder(String[] args) {
         if (args.length > 0) {
            return Paths.get(args[0]);
        }
        return null;
    }


    public static void main(String[] args) {

        Path pathName = extractSearchFolder(args);
        if (pathName == null) {
            System.out.println("No search folder provided");
            System.exit(0);
        }
        if (!validatedFilePath(pathName.toString())) {
            System.out.println("Invalid search folder provided");
            System.exit(0);
        }
        // Get database connection for SAITOOLDB.db
        Path dbPath = Path.of(
                "data", "SAITOOLDB.db"
        );
        String url = "jdbc:sqlite:" + dbPath.toAbsolutePath();

        System.out.println("Program Started...");


        try (Connection conn = DriverManager.getConnection(url)) {
            // Obtain key db properties (or set to defaults)
            PropertyService propertyService = new PropertyService(conn);
            int maxBooksToProcess =  propertyService.getIntProperty(MAX_BOOKS_TO_PROCESS, DEFAULT_MAX_BOOKS_TO_PROCESS);
            boolean findNewBooks =  propertyService.getBooleanProperty(FIND_NEW_BOOKS, DEFAULT_FIND_NEW_BOOKS);
            String bookTypesToProcess =  propertyService.getProperty(BOOK_TYPES_TO_PROCESS, DEFAULT_BOOK_TYPES_TO_PROCESS);

            if (findNewBooks) {
                System.out.println("Processing/searching for new books to process...");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
