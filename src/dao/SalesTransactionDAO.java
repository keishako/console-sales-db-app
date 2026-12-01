package dao;

import db.DBConnection;
import model.SalesTransaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class SalesTransactionDAO {

    // helper function: turns one database row into a SalesTransaction object
    private SalesTransaction toSalesTransaction(ResultSet rs) throws SQLException {
        return new SalesTransaction(
            rs.getInt("transaction_id"),
            rs.getString("transaction_date"),
            rs.getString("customer_number"),
            rs.getString("sales_rep_id"),
            rs.getString("console_code"),
            rs.getString("game_code"),
            rs.getInt("quantity_sold"),
            rs.getDouble("actual_sale_price"),
            rs.getString("transaction_status")
        );
    }

    // helper function: ensures either console_code OR game_code is provided, never both or neither
    private void validateItemCodes(SalesTransaction st) throws SQLException {
        boolean hasConsole = st.getConsoleCode() != null && !st.getConsoleCode().trim().isEmpty();
        boolean hasGame = st.getGameCode() != null && !st.getGameCode().trim().isEmpty();
        if (hasConsole == hasGame) {
            throw new SQLException("Transaction must reference either a console or a game, not both.");
        }
    }

    // helper function: sets a nullable VARCHAR parameter (writes SQL NULL if blank/null)
    private void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    // ADD a sales transaction (transaction_id is AUTO_INCREMENT)
    public void add(SalesTransaction st) throws SQLException {
        validateItemCodes(st);
        String sql = "INSERT INTO sales_transaction "
                   + "(transaction_date, customer_number, sales_rep_id, console_code, game_code, quantity_sold, actual_sale_price, transaction_status)"
                   + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st.getTransactionDate());
            ps.setString(2, st.getCustomerNumber());
            ps.setString(3, st.getSalesRepId());
            setNullableString(ps, 4, st.getConsoleCode());
            setNullableString(ps, 5, st.getGameCode());
            ps.setInt(6, st.getQuantitySold());
            ps.setDouble(7, st.getActualSalePrice());
            ps.setString(8, st.getTransactionStatus());
            ps.executeUpdate();
        }
    }

    // UPDATE an existing sales transaction (based on transaction_id)
    public void update(SalesTransaction st) throws SQLException {
        validateItemCodes(st);
        String sql = "UPDATE sales_transaction SET transaction_date = ?, customer_number = ?, sales_rep_id = ?, "
                   + "console_code = ?, game_code = ?, quantity_sold = ?, actual_sale_price = ?, transaction_status = ?"
                   + " WHERE transaction_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st.getTransactionDate());
            ps.setString(2, st.getCustomerNumber());
            ps.setString(3, st.getSalesRepId());
            setNullableString(ps, 4, st.getConsoleCode());
            setNullableString(ps, 5, st.getGameCode());
            ps.setInt(6, st.getQuantitySold());
            ps.setDouble(7, st.getActualSalePrice());
            ps.setString(8, st.getTransactionStatus());
            ps.setInt(9, st.getTransactionId());
            ps.executeUpdate();
        }
    }

    // DELETE a sales transaction by ID
    public void delete(int transactionId) throws SQLException {
        String sql = "DELETE FROM sales_transaction WHERE transaction_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ps.executeUpdate();
        }
    }

    // VIEW one specific sales transaction (if not found, return null)
    public SalesTransaction getById(int transactionId) throws SQLException {
        String sql = "SELECT * FROM sales_transaction WHERE transaction_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toSalesTransaction(rs);
                }
            }
        }
        return null;
    }

    // LIST all sales transactions
    public List<SalesTransaction> listAll() throws SQLException {
        String sql = "SELECT * FROM sales_transaction ORDER BY transaction_id";
        List<SalesTransaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toSalesTransaction(rs));
            }
        }
        return list;
    }

    // FILTER: list sales transactions for a given month (1-12) and year (e.g., 2024)
    public List<SalesTransaction> listByMonthYear(int month, int year) throws SQLException {
        String sql = "SELECT * FROM sales_transaction WHERE MONTH(transaction_date) = ? AND YEAR(transaction_date) = ? ORDER BY transaction_date";
        List<SalesTransaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toSalesTransaction(rs));
                }
            }
        }
        return list;
    }
}