package _02_SQL_Exceptions;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class db_conection {

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                requiredEnvironmentVariable("NOTES_DB_URL"),
                requiredEnvironmentVariable("NOTES_DB_USER"),
                requiredEnvironmentVariable("NOTES_DB_PASSWORD")
        );
    }

    private static String requiredEnvironmentVariable(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Falta la variable de entorno " + name);
        }
        return value;
    }
}
