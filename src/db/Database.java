package db;

import java.sql.*;

public class Database {
    private static final String URL = "jdbc:sqlite:atm.db";

    public static Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(URL);
    }

    public static void init() {
        try (Connection c = connect();
             Statement s = c.createStatement()) {

            s.execute("""
                CREATE TABLE IF NOT EXISTS users(
                    id INTEGER PRIMARY KEY,
                    username TEXT,
                    password TEXT,
                    pin TEXT,
                    balance REAL DEFAULT 0
                )
            """);

            s.execute("""
                CREATE TABLE IF NOT EXISTS logs(
                    id INTEGER PRIMARY KEY,
                    user_id INTEGER,
                    action TEXT,
                    amount REAL,
                    time TEXT
                )
            """);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}