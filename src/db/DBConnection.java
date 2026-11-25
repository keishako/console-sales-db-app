package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        try(FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch(IOException e) {
            throw new SQLException("Could not read db.properties", e);
        }

        return DriverManager.getConnection( p.getProperty("db.url"),
                                            p.getProperty("db.user"),
                                            p.getProperty("db.password"));
    }
}
