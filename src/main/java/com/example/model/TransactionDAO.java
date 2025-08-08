package com.example.model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.util.DBUtil;

public class TransactionDAO {
    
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

    public BigDecimal getUserBalance(int userId) throws Exception {
        String sql = """
            SELECT
                SUM(CASE WHEN debit_credit = 'CREDIT' THEN amount ELSE 0 END) -
                SUM(CASE WHEN debit_credit = 'DEBIT' THEN amount ELSE 0 END) AS balance
            FROM transactions
            WHERE user_id = ?
        """;

        try (Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal balance = rs.getBigDecimal("balance");
                    return balance != null ? balance : BigDecimal.ZERO;
                }
            }
        }

        return BigDecimal.ZERO;
    }


    public boolean transferFunds(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String kodeBankTujuan) throws Exception {
        String findUserSql = "SELECT id, bank_id FROM users WHERE account_number = ?";
        String findBankSql = "SELECT name FROM bank WHERE code = ?";
        String insertTransactionSql = """
            INSERT INTO transactions (user_id, transaction_type, debit_credit, amount, description)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            try (
                PreparedStatement findUserStmt = conn.prepareStatement(findUserSql);
                PreparedStatement insertTxnStmt = conn.prepareStatement(insertTransactionSql);
                PreparedStatement checkBankStmt = conn.prepareStatement(findBankSql);
            ) {

                int fromUserId = -1;
                int fromBankId = -1;
                findUserStmt.setString(1, fromAccountNumber);
                try (ResultSet rsFrom = findUserStmt.executeQuery()) {
                    if (rsFrom.next()) {
                        fromUserId = rsFrom.getInt("id");
                        fromBankId = rsFrom.getInt("bank_id");
                    } else {
                        throw new Exception("Pengirim tidak ditemukan.");
                    }
                }

                int toUserId = -1;
                int toBankId = -1;
                findUserStmt.setString(1, toAccountNumber);
                try (ResultSet rsTo = findUserStmt.executeQuery()) {
                    if (rsTo.next()) {
                        toUserId = rsTo.getInt("id");
                        toBankId = rsTo.getInt("bank_id");
                    } else {
                        throw new Exception(" Penerima tidak ditemukan.");
                    }
                }

                String transferBank = "";
                if (fromBankId != toBankId) {
                    if (kodeBankTujuan == null || kodeBankTujuan.trim().isEmpty()) {
                        throw new Exception("Transfer antar bank memerlukan kode bank tujuan.");
                    }
                    checkBankStmt.setString(1, kodeBankTujuan);
                    try (ResultSet rsBank = checkBankStmt.executeQuery()) {
                        if (rsBank.next()) {
                                String namaBank = rsBank.getString("name");
                                transferBank = "bank " + namaBank;
                            }else{
                               throw new Exception("Kode bank tujuan tidak valid.");
                            }
                        }
                } else {
                    transferBank = "antar bank";
                }
    
                BigDecimal balance = getUserBalance(fromUserId);
                if (balance.compareTo(amount) < 0) {
                    throw new Exception("Saldo pengirim tidak cukup. Saldo: " + balance);
                }

                insertTxnStmt.setInt(1, fromUserId);
                insertTxnStmt.setString(2, "TRANSFER");
                insertTxnStmt.setString(3, "DEBIT");
                insertTxnStmt.setBigDecimal(4, amount);
                insertTxnStmt.setString(5, "Transfer ke " + transferBank + " " + toAccountNumber);
                insertTxnStmt.executeUpdate();

                insertTxnStmt.setInt(1, toUserId);
                insertTxnStmt.setString(2, "TRANSFER");
                insertTxnStmt.setString(3, "CREDIT");
                insertTxnStmt.setBigDecimal(4, amount);
                insertTxnStmt.setString(5, "Transfer dari " + transferBank + " " + fromAccountNumber);
                insertTxnStmt.executeUpdate();

                conn.commit();
                return true;

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Transaction> getTransactionHistory(String accountNumber, LocalDate startDate, LocalDate endDate) throws Exception {
        String sql = """
            SELECT t.id, t.transaction_type, t.debit_credit, t.amount, t.transaction_date, t.description
            FROM transactions t
            JOIN users u ON t.user_id = u.id
            WHERE u.account_number = ?
            AND DATE(t.transaction_date) BETWEEN ? AND ?
            ORDER BY t.transaction_date DESC
        """;

        List<Transaction> historyList = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            pstmt.setDate(2, java.sql.Date.valueOf(startDate));
            pstmt.setDate(3, java.sql.Date.valueOf(endDate));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction trx = new Transaction();
                    trx.setId(rs.getInt("id"));
                    trx.setTransactionType(rs.getString("transaction_type"));
                    trx.setDebitCredit(rs.getString("debit_credit"));
                    trx.setAmount(rs.getBigDecimal("amount"));
                    trx.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());
                    trx.setDescription(rs.getString("description"));

                    historyList.add(trx);
                }
            }
        }

        return historyList;
    }
}
