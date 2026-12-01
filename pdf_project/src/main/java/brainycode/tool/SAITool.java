package brainycode.tool;

import brainycode.tool.db.ProcessBooksForSearch;
import brainycode.tool.db.ProcessNewBookFound;
import brainycode.tool.dbconfig.PropertyService;
import brainycode.tool.utility.FileManager;
import brainycode.tool.utility.Utility;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class SAITool {
    public static String MAX_BOOKS_TO_PROCESS = "MAX_BOOKS_TO_PROCESS";
    public static int DEFAULT_MAX_BOOKS_TO_PROCESS = 100;
    public static String FIND_NEW_BOOKS = "FIND_NEW_BOOKS";
    public static boolean DEFAULT_FIND_NEW_BOOKS = true;
    public static String BOOK_TYPES_TO_PROCESS = "BOOK_TYPES_TO_PROCESS";
    public static String DEFAULT_BOOK_TYPES_TO_PROCESS = "ALL";

    private final Connection conn;

    public SAITool(Connection conn) {
        this.conn = conn;
    }

    private boolean insertIfNeeded(Path path) {
        boolean result = true;
        try {
            ProcessNewBookFound processNewBookFound = new ProcessNewBookFound(conn);
            processNewBookFound.insertBook(path);
        } catch (Exception e) {
            System.err.println("Error processing: " + path);
            e.printStackTrace();
            result = false;
        } finally {
            return result;
        }
    }



    public void findNewBooks(Path pathName) {
        System.out.println("findNewBooks invoked.");
        long count = 0;
        try (var paths = Files.walk(pathName)) {
            count = paths
                    .filter(Files::isRegularFile)
                    .filter(Utility::isWantedFile)
                    .filter(this::insertIfNeeded)
                    .count();

        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("findNewBooks completed. Number of regular files: " + count);

    }

    public void processBooks(int maxBooksToProcess, String bookTypesToProcess) throws SQLException, ClassNotFoundException {
        System.out.println("processBooks invoked. Processing: " + maxBooksToProcess + " books.");
        ProcessBooksForSearch processBooksForSearch = new ProcessBooksForSearch(conn);
        processBooksForSearch.processBooksForSearch(bookTypesToProcess, maxBooksToProcess);
    }

    public static void main(String[] args) {
        System.out.println("Program Started...");
        // Check the root folder to start our search
        Path pathName = FileManager.extractSearchFolder(args);
        if (pathName == null) {
            System.out.println("No search folder provided");
            System.exit(0);
        }
        if (!FileManager.validatedFilePath(pathName.toString())) {
            System.out.println("Invalid search folder provided");
            System.exit(0);
        }
        // Get database connection for SAITOOLDB.db
        Path dbPath = Path.of(
                "data", "SAITOOLDB.db"
        );
        String url = "jdbc:sqlite:" + dbPath.toAbsolutePath();

        try (Connection conn = DriverManager.getConnection(url)) {
            // We are in business!
            SAITool saitTool = new SAITool(conn);

            // Obtain key SAITool properties (or set to defaults)
            PropertyService propertyService = new PropertyService(conn);
            int maxBooksToProcess =
                    propertyService.getIntProperty(MAX_BOOKS_TO_PROCESS, DEFAULT_MAX_BOOKS_TO_PROCESS);
            boolean findNewBooks =
                    propertyService.getBooleanProperty(FIND_NEW_BOOKS, DEFAULT_FIND_NEW_BOOKS);
            String bookTypesToProcess =
                    propertyService.getProperty(BOOK_TYPES_TO_PROCESS, DEFAULT_BOOK_TYPES_TO_PROCESS);

            if (findNewBooks) {
                System.out.println("Processing/searching for new books to process...");
                saitTool.findNewBooks(pathName);
            }
            // Now process all books set to "Pending"
            if (maxBooksToProcess > 0) {
                saitTool.processBooks(maxBooksToProcess, bookTypesToProcess);
            }
            System.out.println("Program Completed.");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


}
