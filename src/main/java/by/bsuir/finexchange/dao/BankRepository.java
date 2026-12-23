package by.bsuir.finexchange.dao;

import by.bsuir.finexchange.exceptions.InsufficientFundsException;
import by.bsuir.finexchange.patterns.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** JDBC DAO для транзакционных банковских операций и аудита в PostgreSQL. */
public class BankRepository {
    private final DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    public List<String> findAccountsByUsername(String username) throws SQLException {
        String sql = "SELECT a.account_id, a.account_number, a.currency, a.balance, a.reserved_amount, a.status FROM bank_accounts a JOIN users u ON u.user_id = a.user_id WHERE u.username = ? ORDER BY a.account_id";
        List<String> rows = new ArrayList<>();
        try (Connection c = dbConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(rs.getLong("account_id") + "|" + rs.getString("account_number") + "|"
                            + rs.getString("currency") + "|" + rs.getBigDecimal("balance") + "|"
                            + rs.getBigDecimal("reserved_amount") + "|" + rs.getString("status"));
                }
            }
        }
        return rows;
    }

    public BigDecimal deposit(long accountId, BigDecimal amount, String description) throws SQLException {
        try (Connection c = dbConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal updated = updateBalance(c, accountId, amount);
                insertTransaction(c, accountId, "DEPOSIT", amount, description);
                insertAudit(c, null, "DEPOSIT", "bank_accounts", accountId, "Пополнение на " + amount);
                c.commit();
                return updated;
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public BigDecimal withdraw(long accountId, BigDecimal amount, String description)
            throws SQLException, InsufficientFundsException {
        try (Connection c = dbConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                ensureSufficientBalance(c, accountId, amount);
                BigDecimal updated = updateBalance(c, accountId, amount.negate());
                insertTransaction(c, accountId, "WITHDRAWAL", amount, description);
                insertAudit(c, null, "WITHDRAWAL", "bank_accounts", accountId, "Снятие " + amount);
                c.commit();
                return updated;
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void transfer(long fromAccountId, long toAccountId, BigDecimal amount)
            throws SQLException, InsufficientFundsException {
        try (Connection c = dbConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                ensureSufficientBalance(c, fromAccountId, amount);
                updateBalance(c, fromAccountId, amount.negate());
                updateBalance(c, toAccountId, amount);
                insertTransaction(c, fromAccountId, "TRANSFER_OUT", amount, "Перевод на счёт #" + toAccountId);
                insertTransaction(c, toAccountId, "TRANSFER_IN", amount, "Перевод со счёта #" + fromAccountId);
                insertAudit(c, null, "TRANSFER", "bank_accounts", fromAccountId, "Перевод " + amount + " -> #" + toAccountId);
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void ensureSufficientBalance(Connection c, long accountId, BigDecimal required)
            throws SQLException, InsufficientFundsException {
        String sql = "SELECT balance, reserved_amount FROM bank_accounts WHERE account_id = ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Счёт не найден: " + accountId);
                }
                BigDecimal available = rs.getBigDecimal("balance").subtract(rs.getBigDecimal("reserved_amount"));
                if (available.compareTo(required) < 0) {
                    throw new InsufficientFundsException("Недостаточно средств. Доступно: " + available);
                }
            }
        }
    }

    private BigDecimal updateBalance(Connection c, long accountId, BigDecimal delta) throws SQLException {
        String sql = "UPDATE bank_accounts SET balance = balance + ? WHERE account_id = ? RETURNING balance";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, delta);
            ps.setLong(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private void insertTransaction(Connection c, long accountId, String type, BigDecimal amount, String desc) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, tx_type, amount, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, desc);
            ps.executeUpdate();
        }
    }

    public void insertAudit(Connection c, Long userId, String action, String entityType, Long entityId, String details) throws SQLException {
        String sql = "INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId == null) ps.setNull(1, Types.BIGINT); else ps.setLong(1, userId);
            ps.setString(2, action);
            ps.setString(3, entityType);
            if (entityId == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, entityId);
            ps.setString(5, details);
            ps.executeUpdate();
        }
    }
}
