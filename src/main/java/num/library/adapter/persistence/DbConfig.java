package num.library.adapter.persistence;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DbConfig {

    private static String URL;
    private static String USER;
    private static String PASSWORD;

    static {
        try {
            Properties props = new Properties();
            InputStream input = DbConfig.class.getClassLoader().getResourceAsStream("db.properties");
            if (input != null) { props.load(input); }

            URL = System.getenv("DB_URL");
            USER = System.getenv("DB_USER");
            PASSWORD = System.getenv("DB_PASSWORD");

            if (URL == null) URL = props.getProperty("db.url");
            if (USER == null) USER = props.getProperty("db.user");
            if (PASSWORD == null) PASSWORD = props.getProperty("db.password");
            if (URL == null || USER == null || PASSWORD == null) {
                throw new RuntimeException("Database config missing!");
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
