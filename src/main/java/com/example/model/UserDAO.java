package com.example.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;

import com.example.util.DBUtil;

public class UserDAO {

    public User checkLogin(String accountNumber, String password){
        String query = "SELECT * FROM users WHERE account_number = ? AND password = ?";
        try (Connection conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, accountNumber);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setAccountNumber(rs.getString("account_number"));
                user.setPassword(rs.getString("password"));

                // Generate token (gunakan JWT atau UUID untuk yang lebih aman)
                String rawToken = accountNumber + ":" + password;
                String token = Base64.getEncoder().encodeToString(rawToken.getBytes());
                user.setToken(token);

                return user;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public User getById(int id) throws Exception {
        String sql = "SELECT * from users WHEREid = ?";
        try (Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("account_name"),
                    rs.getString("account_number"),
                    rs.getString("password"),
                    rs.getString("mother_name"),
                    rs.getInt("bank_id")
                );

                return user;
            }
        }
        return null;
    }

    public User getHistoryByAccountNumber(String accountNumber) throws Exception {
        String sql = """
            SELECT t.id, t.transaction_type, t.debit_credit, t.amount, t.transaction_date, t.description 
            FROM transactions t 
            JOIN users u ON t.user_id = u.id  
            WHERE u.account_number = ? ORDER BY t.transaction_date DESC
        """;

        try (Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("account_name"),
                    rs.getString("account_number"),
                    rs.getString("password"),
                    rs.getString("mother_name"),
                    rs.getInt("bank_id")
                );

                return user;
            }
        }
        return null;
    }
}
