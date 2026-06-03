package service;

import model.Info;
import util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
// todo  交易记录数据
    public void insert(Connection conn, String accountNumber, Info info) throws SQLException {
        String sql = "INSERT INTO transaction_record "
                + "(account_number, type, amount, remain_balance) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, info.getType());
            ps.setBigDecimal(3, BigDecimal.valueOf(info.getAmount()));
            ps.setBigDecimal(4, BigDecimal.valueOf(info.getRemainBalance()));
            ps.executeUpdate();
        }
    }

    public void insertAutoCommit(String accountNumber, Info info) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            insert(conn, accountNumber, info);
        }
    }

    public List<Info> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM transaction_record WHERE account_number = ? "
                + "ORDER BY create_time ASC";
        List<Info> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
//                java.text.SimpleDateFormat sdf =
//                        new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                while (rs.next()) {
                    String type = rs.getString("type");
                    double amount = rs.getBigDecimal("amount").doubleValue();
                    double remain = rs.getBigDecimal("remain_balance").doubleValue();
                    Info info = new Info(type, amount, remain);
                    list.add(info);
                }
            }
        }
        return list;
    }
}