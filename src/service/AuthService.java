package service;

import db.Database;
import model.User;

import java.sql.*;

public class AuthService {

    public static boolean register(String u, String p, String pin) {
        try (Connection c = Database.connect()) {
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users(username,password,pin) VALUES(?,?,?)"
            );
            ps.setString(1, u);
            ps.setString(2, p);
            ps.setString(3, pin);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static User login(String u, String p) {
        try (Connection c = Database.connect()) {
            PreparedStatement ps = c.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?"
            );
            ps.setString(1, u);
            ps.setString(2, p);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.id = rs.getInt("id");
                user.username = rs.getString("username");
                user.pin = rs.getString("pin");
                user.balance = rs.getDouble("balance");
                return user;
            }
        } catch (Exception e) {}
        return null;
    }

    public static User getUserById(int id) {
        try (Connection c = Database.connect()) {
            PreparedStatement ps = c.prepareStatement(
                    "SELECT id,username,pin,balance FROM users WHERE id=?"
            );
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.id = rs.getInt("id");
                user.username = rs.getString("username");
                user.pin = rs.getString("pin");
                user.balance = rs.getDouble("balance");
                return user;
            }
        } catch (Exception e) {}
        return null;
    }
}