package brainycode.tool.db;

import brainycode.tool.BookProcessor;
import brainycode.tool.BookProcessorFactory;
import brainycode.tool.BookType;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProcessBooksForSearch {

    final Connection conn;
    List<String> params = new ArrayList<>();

    public ProcessBooksForSearch(Connection conn) {
        this.conn = conn;
    }

    public String buildSQL(String bookTypes, int maxBooksToProcess) {
        StringBuilder sql = new StringBuilder(
                """
                SELECT ID, FULL_PATH, BOOK_TYPE
                FROM BOOKS_TO_PROCESS
                WHERE STATUS = 'PENDING'
                """
        );

        if (!"ALL".equalsIgnoreCase(bookTypes)) {
            List<String> types = Arrays.stream(bookTypes.split(","))
                    .map(String::trim)
                    .map(String::toUpperCase)
                    .toList();
            sql.append(" AND BOOK_TYPE IN (");
            for (int i=0; i < types.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
                params.add(types.get(i));
            }
            sql.append(")");
        }
        sql.append(" LIMIT ?");
        return sql.toString();
    }

        public void processBooksForSearch(String bookTypes, int maxBooksToProcess) throws SQLException {
            String sql = buildSQL(bookTypes, maxBooksToProcess);
            PreparedStatement ps = conn.prepareStatement(sql);
            int parameterIndex = 1;
            for (String type: params) {
                ps.setString(parameterIndex++, type);
            }
            ps.setInt(parameterIndex, maxBooksToProcess);
            // Process results
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("ID");
                    String fullPath = rs.getString("FULL_PATH");
                    String bookType = rs.getString("BOOK_TYPE");
                    processSingleBook(id, fullPath, bookType);
                }
            }

        }

    private void processSingleBook(long bookId, String fullPath, String bookType) {
        try {
            conn.setAutoCommit(false);  // starts a transaction
            markProcessingBook(bookId); // mark the books as being processed
            Path path = Path.of(fullPath);
            BookType theBookType = BookType.valueOf(bookType.toUpperCase());
            BookProcessor bookProcessor =
                    BookProcessorFactory.getProcessor(theBookType);
            String extractedText = bookProcessor.extractText(path);
            insertOrUpdateDocument(path);
            insertOrUpdateContent(path, extractedText);
            markProcessedBook(bookId);
            conn.commit();
        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            try {
                markFailedBook(bookId, e.getMessage());
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void markProcessedBook(long bookId) {
    }

    private void insertOrUpdateContent(Path path, String extractedText) {
        
    }

    private void insertOrUpdateDocument(Path path) {
        
    }

    private String extractText(Path path) {
        return null;
    }

    // Invoked to set a book being processed from PENDING --> PROCESSING
    private void markProcessingBook(long bookId) throws SQLException {
        String sql =
                """
                UPDATE BOOKS_TO_PROCESS
                    SET STATUS = 'PROCESSING',
                    LAST_ATTEMPT = CURRENT_TIMESTAMP,
                    RETRY_COUNT = RETRY_COUNT + 1
                WHERE ID = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            ps.executeUpdate();
        }
    }

    private void markFailedBook(long bookId, String message) throws SQLException {
    }
}
