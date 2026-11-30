package brainycode.tool.db;

import brainycode.tool.utility.Utility;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ProcessNewBookFound {
    final Connection connection;

    public ProcessNewBookFound(Connection connection) {
        this.connection = connection;
    }
    
    public boolean insertIfNeeded(Path path) {
        try {
                 insertBook(path);
        } catch (Exception e) {
            System.err.println("Error processing: " + path);
            e.printStackTrace();
        } finally {
            return true;
        }
    }

    public void insertBook(Path path) throws SQLException {

        String sql = """
            INSERT OR IGNORE INTO BOOKS_TO_PROCESS
                (FULL_PATH, BOOK_TYPE, STATUS)
            VALUES
                (?, ?, 'PENDING')
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, path.toAbsolutePath().toString());
            ps.setString(2, Utility.determineBookType(path));

            int rowsInserted = ps.executeUpdate();

            if (rowsInserted == 1) {
                System.out.println("Added: " + path);
            } else {
                System.out.println("Already exists: " + path);
            }
        }
    }
}
