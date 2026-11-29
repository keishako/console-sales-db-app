package dao;

import db.DBConnection;
import model.ConsoleSalesRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    // helper function: turns one result to a ConsoleSalesRow
    private ConsoleSalesRow toRow(ResultSet rs) throws SQLException {
        return new ConsoleSalesRow(
            rs.getString("console_code"),
            rs.getString("console_name"),
            rs.getString("brand"),
            rs.getInt("quantity_in_stock"),
            rs.getInt("number_of_transactions"),
            rs.getInt("units_sold"),
            rs.getDouble("total_sales"),
            rs.getDouble("average_sales")
        );
    }

    // year dropdown, every year that has at least one transaction
    public List<Integer> listYears() throws SQLException {
        String sql = "SELECT DISTINCT YEAR(transaction_date) AS sales_year FROM sales_transaction ORDER BY sales_year";
        List<Integer> years = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    years.add(rs.getInt("sales_year"));
                }
            }

        return years;
    }

    // yearly brand sales report (for Xbox, PlayStation, Nintendo reports)
    public List<ConsoleSalesRow> getBrandSalesReport(String brand, int year) throws SQLException {
        String sql = "SELECT c.console_code, c.console_name, c.brand, c.quantity_in_stock,"
                    + " COUNT(t.transaction_id) AS number_of_transactions,"
                    + " SUM(t.quantity_sold) AS units_sold,"
                    + " SUM(t.quantity_sold * t.actual_sale_price) AS total_sales,"
                    + " SUM(t.quantity_sold * t.actual_sale_price) / NULLIF(COUNT(t.transaction_id), 0) AS average_sales"
                    + " FROM console c"
                    + " LEFT JOIN sales_transaction t"
                    + " ON t.console_code = c.console_code"
                    + " AND t.transaction_status = 'Completed'"
                    + " AND YEAR(t.transaction_date) = ?"
                    + " WHERE c.brand = ?"
                    + " GROUP BY c.console_code, c.console_name, c.brand, c.quantity_in_stock, c.release_year"
                    + " ORDER BY c.release_year";
        List<ConsoleSalesRow> rows = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, year);             // 1st is the year (inside LEFT JOIN)
                ps.setString(2, brand);        // 2nd is the brand (in WHERE)
                try(ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        rows.add(toRow(rs));
                    }
                }
            }

        return rows;
    }

    // yearly average sales report
    public List<ConsoleSalesRow> getAverageSalesReport(int year) throws SQLException {
        String sql = "SELECT c.console_code, c.console_name, c.brand, c.quantity_in_stock,"
                    + " COUNT(t.transaction_id) AS number_of_transactions,"
                    + " SUM(t.quantity_sold) AS units_sold,"
                    + " SUM(t.quantity_sold * t.actual_sale_price) AS total_sales,"
                    + " SUM(t.quantity_sold * t.actual_sale_price) / COUNT(t.transaction_id) AS average_sales"
                    + " FROM sales_transaction t"
                    + " JOIN console c ON t.console_code = c.console_code"
                    + " WHERE t.transaction_status = 'Completed'"
                    + " AND YEAR(t.transaction_date) = ?"
                    + " GROUP BY c.console_code, c.console_name, c.brand, c.quantity_in_stock"
                    + " ORDER BY total_sales DESC";
        List<ConsoleSalesRow> rows = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, year);
                try(ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        rows.add(toRow(rs));
                    }
                }
            }

        return rows;
    }
}
