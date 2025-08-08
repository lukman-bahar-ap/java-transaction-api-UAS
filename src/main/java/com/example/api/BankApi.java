package com.example.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

import com.example.model.Transaction;
import com.example.model.TransactionDAO;
import com.example.model.User;
import com.example.model.UserDAO;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/bank/*")
public class BankApi extends HttpServlet {

    private final UserDAO uDao = new UserDAO();
    private final TransactionDAO tDao = new TransactionDAO();

    private boolean checkAuth(HttpServletRequest req) {
        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) return false;

        try {
            String token = auth.substring("Bearer ".length());
            String decoded = new String(Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":", 2);

            if (parts.length != 2) return false;
            String accountNumber = parts[0];
            String password = parts[1];

            User user = uDao.checkLogin(accountNumber, password);
            return user != null;

        } catch (Exception e) {
            return false;
        }
    }

    private void sendJson(HttpServletResponse res, String json) throws IOException {
        res.setContentType("application/json");
        res.getWriter().write(json);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
            if ("/history".equals(path)) {
                if (!checkAuth(req)) {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    sendJson(res, "{\"error\":\"Unauthorized\"}");
                    return;
                }

                String accountNumber = req.getParameter("accountNumber");
                String start = req.getParameter("startDate");
                String end = req.getParameter("endDate");

                if (accountNumber == null || start == null || end == null) {
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    sendJson(res, "{\"error\":\"Missing parameters\"}");
                    return;
                }

                LocalDate startDate = LocalDate.parse(start);
                LocalDate endDate = LocalDate.parse(end);

                List<Transaction> history = tDao.getTransactionHistory(accountNumber, startDate, endDate);
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < history.size(); i++) {
                    Transaction t = history.get(i);
                    json.append(t.toJson());
                    if (i < history.size() - 1) json.append(",");
                }
                json.append("]");
                sendJson(res, json.toString());
            } else {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                sendJson(res, "{\"error\":\"Not Found\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            sendJson(res, "{\"error\":\"Server Error\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
           if ("/login".equals(path) && "POST".equalsIgnoreCase(req.getMethod())) {
                // Ambil JSON body dari request
                BufferedReader reader = req.getReader();
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                String body = sb.toString();
                String accountNumber = null;
                String password = null;

                try {
                    body = body.replaceAll("[{}\"]", ""); // Hapus karakter JSON
                    String[] parts = body.split(",");
                    for (String part : parts) {
                        String[] keyValue = part.split(":");
                        if ("accountNumber".equals(keyValue[0].trim())) {
                            accountNumber = keyValue[1].trim();
                        } else if ("password".equals(keyValue[0].trim())) {
                            password = keyValue[1].trim();
                        }
                    }
                } catch (Exception e) {
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    res.getWriter().write("{\"error\":\"Invalid JSON format\"}");
                    return;
                }

                User user = uDao.checkLogin(accountNumber, password);

                if (user != null) {
                    String token = user.getToken();
                    res.setStatus(HttpServletResponse.SC_OK);
                    res.setContentType("application/json");
                    res.getWriter().write("{\"message\":\"Login successful\",\"token\":\"" + token + "\"}");
                } else {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.getWriter().write("{\"error\":\"Invalid credentials\"}");
                }
            } else if ("/transfer".equals(path) && "POST".equalsIgnoreCase(req.getMethod())) {
                if (!checkAuth(req)) {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    sendJson(res, "{\"error\":\"Unauthorized\"}");
                    return;
                }

                BufferedReader reader = req.getReader();
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }

                String from = null;
                String to = null;
                BigDecimal amount = null;
                String kodeBankTujuan = null;
                try {
                    String body = sb.toString();
                    body = body.replaceAll("[{}\"]", "");
                    String[] parts = body.split(",");
                    for (String part : parts) {
                        String[] keyValue = part.split(":");
                        if ("from".equals(keyValue[0].trim())) {
                            from = keyValue[1].trim();
                        } else if ("to".equals(keyValue[0].trim())) {
                            to = keyValue[1].trim();
                        } else if ("amount".equals(keyValue[0].trim())) {
                            amount = new BigDecimal(keyValue[1].trim());
                    
                        } else if ("bankCode".equals(keyValue[0].trim())) {
                            kodeBankTujuan = keyValue[1].trim();
                        }
                    }

                    if (from == null || to == null || amount == null) {
                        res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        sendJson(res, "{\"error\":\"Missing or invalid parameters\"}");
                        return;
                    }

                } catch (Exception e) {
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    sendJson(res, "{\"error\":\"Invalid JSON format\"}");
                    return;
                }

                boolean success = tDao.transferFunds(from, to, amount, kodeBankTujuan);
                if (success) {
                    sendJson(res, "{\"status\":\"Transfer successful\"}");
                } else {
                    res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    sendJson(res, "{\"error\":\"Transfer failed. Check account numbers or balance.\"}");
                }

            } else {
                res.setStatus(404);
                sendJson(res, "{\"error\":\"Not Found\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            sendJson(res, "{\"error\":\""+e.getMessage()+"\"}");
        }
    }
}
