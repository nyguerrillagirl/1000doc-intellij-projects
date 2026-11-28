package brainycode.tool;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public class SQLiteSchemaViewer {

    public static void main(String[] args) throws Exception {

        Path dbPath = Path.of(
                "data", "SAITOOLDB.db"
        );
        String url = "jdbc:sqlite:" + dbPath.toAbsolutePath();

        System.out.println("Program Started...");


        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("Opened database successfully");
            // Get all user tables
            String tableSql = """
                SELECT name, sql
                FROM sqlite_master
                WHERE type='table'
                AND name NOT LIKE 'sqlite_%'
                ORDER BY name
                """;

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(tableSql)) {
                System.out.println("query: executed.");
                while (rs.next()) {

                    String tableName = rs.getString("name");
                    String createSql = rs.getString("sql");

                    System.out.println("================================================");
                    System.out.println("TABLE: " + tableName);
                    System.out.println("================================================");

                    System.out.println("\nCREATE STATEMENT:");
                    System.out.println(createSql);

                    System.out.println("\nCOLUMNS:");

                    try (Statement colStmt = conn.createStatement();
                         ResultSet colRs =
                                 colStmt.executeQuery("PRAGMA table_info('" + tableName + "')")) {

                        while (colRs.next()) {
                            System.out.printf(
                                    "  %-20s %-15s NOT NULL=%s PK=%s%n",
                                    colRs.getString("name"),
                                    colRs.getString("type"),
                                    colRs.getInt("notnull"),
                                    colRs.getInt("pk")
                            );
                        }
                    }

                    System.out.println();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            System.out.println("Program Ended...");
        }
    }
}
