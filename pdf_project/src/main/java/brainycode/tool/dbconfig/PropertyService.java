package brainycode.tool.dbconfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PropertyService {

    private final Connection connection;

    public PropertyService(Connection connection) {
        this.connection = connection;
    }

    public String getProperty(String propertyName, String defaultValue) {
        String sql =
                """
                SELECT PROPERTY_VALUE
                FROM SAITOOL_PROPERTIES
                WHERE PROPERTY_NAME = ?
                """;
        try(PreparedStatement ps =
                connection.prepareStatement(sql)) {
            ps.setString(1, propertyName);
            try(ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("PROPERTY_VALUE");
                }
                return defaultValue;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read property: " + propertyName, e);
        }
    }

    public int getIntProperty(String propertyName, int defaultValue) {
        String value = getProperty(propertyName, null);
        if (value == null) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public boolean getBooleanProperty(String propertyName, boolean defaultValue) {

        Boolean value = parseBoolean(getProperty(propertyName, null));
        return (value != null)
                ? value
                : defaultValue;
    }

    private Boolean parseBoolean(String value) {

        if (value == null) {
            return null;
        }

        switch (value.trim().toUpperCase()) {
            case "1":
            case "YES":
            case "TRUE":
                return Boolean.TRUE;

            case "0":
            case "NO":
            case "FALSE":
                return Boolean.FALSE;

            default:
                return null;
        }
    }
}
