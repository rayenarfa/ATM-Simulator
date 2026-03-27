package service;

import db.Database;
import model.User;

import java.sql.*;
import java.time.LocalDateTime;

public class AccountService {

    public static boolean deposit(User u, double amount, String enteredPin) {
        if (u == null) return false;
        if (amount <= 0) return false;
        if (!util.PinUtil.valid(enteredPin)) return false;

        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);

            PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET balance = balance + ? WHERE id=? AND pin=?"
            );
            ps.setDouble(1, amount);
            ps.setInt(2, u.id);
            ps.setString(3, enteredPin);
            int updated = ps.executeUpdate();

            if (updated != 1) {
                c.rollback();
                return false;
            }

            insertLog(c, u.id, "deposit", amount);
            c.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean withdraw(User u, double amount, String enteredPin) {
        if (u == null) return false;
        if (amount <= 0) return false;
        if (!util.PinUtil.valid(enteredPin)) return false;

        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);

            PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET balance = balance - ? WHERE id=? AND pin=? AND balance >= ?"
            );
            ps.setDouble(1, amount);
            ps.setInt(2, u.id);
            ps.setString(3, enteredPin);
            ps.setDouble(4, amount);
            int updated = ps.executeUpdate();

            if (updated != 1) {
                c.rollback();
                return false;
            }

            // Keep existing convention: withdrawals are negative amounts.
            insertLog(c, u.id, "withdraw", -amount);
            c.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean changePin(User u, String newPin) {
        if (u == null) return false;
        if (!util.PinUtil.valid(newPin)) return false;

        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);

            PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET pin=? WHERE id=?"
            );
            ps.setString(1, newPin);
            ps.setInt(2, u.id);

            int updated = ps.executeUpdate();
            if (updated != 1) {
                c.rollback();
                return false;
            }

            // Not a deposit/withdraw transaction, but useful for simulation visibility.
            insertLog(c, u.id, "change_pin", 0);
            c.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void insertLog(Connection c, int userId, String action, double amount) throws SQLException {
        PreparedStatement log = c.prepareStatement(
                "INSERT INTO logs(user_id,action,amount,time) VALUES(?,?,?,?)"
        );
        log.setInt(1, userId);
        log.setString(2, action);
        log.setDouble(3, amount);
        log.setString(4, LocalDateTime.now().toString());
        log.executeUpdate();
    }
}