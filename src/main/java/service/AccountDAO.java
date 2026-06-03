package service;

import model.Account;
import model.AccountStatus;
import util.DBUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    // todo 账户数据访问对象

    public void insert(Account account) throws SQLException {
        String sql = "INSERT INTO account "
                + "(account_number, holder_name, id_card, password_hash, balance, status, last_active, wrong_count) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, account.getAccountNumber());
            ps.setString(2, account.getHolderName());
            ps.setString(3, account.getIdCard());
            ps.setString(4, account.getPasswordHash());
            ps.setBigDecimal(5, BigDecimal.valueOf(account.getBalance()));
            ps.setString(6, account.getStatus().name());
            ps.setLong(7, account.getLastActiveTime());
            ps.setInt(8, account.getWrongPwdCount());
            ps.executeUpdate();
        }
    }

    public Account findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM account WHERE account_number = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rowToAccount(rs);
            }
        }
    }

    public List<Account> listActiveAccounts() throws SQLException {
        String sql = "SELECT * FROM account WHERE status != 'CLOSED'";
        List<Account> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(rowToAccount(rs));
            }
        }
        return list;
    }

    public void updateBalance(String accountNumber, double balance) throws SQLException {
        String sql = "UPDATE account SET balance = ?, last_active = ? WHERE account_number = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, BigDecimal.valueOf(balance));
            ps.setLong(2, System.currentTimeMillis());
            ps.setString(3, accountNumber);
            ps.executeUpdate();
        }
    }

    public void updateStatus(String accountNumber, AccountStatus status) throws SQLException {
        String sql = "UPDATE account SET status = ?, last_active = ? WHERE account_number = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, System.currentTimeMillis());
            ps.setString(3, accountNumber);
            ps.executeUpdate();
        }
    }

    public void updateWrongCount(String accountNumber, int count) throws SQLException {
        String sql = "UPDATE account SET wrong_count = ? WHERE account_number = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, count);
            ps.setString(2, accountNumber);
            ps.executeUpdate();
        }
    }

    public void updateBalanceAndStatus(Connection conn,
                                        String accountNumber,
                                        double balance,
                                        AccountStatus status) throws SQLException {
        String sql = "UPDATE account SET balance = ?, status = ?, last_active = ? WHERE account_number = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, BigDecimal.valueOf(balance));
            ps.setString(2, status.name());
            ps.setLong(3, System.currentTimeMillis());
            ps.setString(4, accountNumber);
            ps.executeUpdate();
        }
    }

    // 行级锁
    public Account findByAccountNumberInTx(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT * FROM account WHERE account_number = ? FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return rowToAccount(rs);
            }
        }
    }

    private Account rowToAccount(ResultSet rs) throws SQLException {
        return new Account(
                rs.getString("account_number"),
                rs.getString("holder_name"),
                rs.getString("id_card"),
                rs.getString("password_hash"),
                rs.getBigDecimal("balance").doubleValue(),
                AccountStatus.valueOf(rs.getString("status")),
                rs.getLong("last_active"),
                rs.getInt("wrong_count")
        );
    }
}