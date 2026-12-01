
package dao;

import db.DBConnection;
import model.Console;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConsoleDAO {

    private Console toConsole(ResultSet rs) throws SQLException {
        return new Console(
            rs.getString("console_code"),
            rs.getString("console_name"),
            rs.getString("description"),
            rs.getDouble("unit_price"),
            rs.getInt("quantity_in_stock"),
            rs.getInt("release_year"),
            rs.getBoolean("discontinued"),
            rs.getString("brand")
        );
    }

    public void add(Console c) throws SQLException {
        String sql = "INSERT INTO console (console_code, console_name, description, "
                   + "unit_price, quantity_in_stock, release_year, discontinued, brand) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getConsoleCode());
            ps.setString(2, c.getConsoleName());
            ps.setString(3, c.getDescription());
            ps.setDouble(4, c.getUnitPrice());
            ps.setInt(5, c.getQuantityInStock());
            ps.setInt(6, c.getReleaseYear());
            ps.setBoolean(7, c.isDiscontinued());
            ps.setString(8, c.getBrand());

            ps.executeUpdate();
        }
    }

    public void update(Console c) throws SQLException {
        String sql = "UPDATE console SET console_name = ?, description = ?, "
                   + "unit_price = ?, quantity_in_stock = ?, release_year = ?, "
                   + "discontinued = ?, brand = ? WHERE console_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getConsoleName());
            ps.setString(2, c.getDescription());
            ps.setDouble(3, c.getUnitPrice());
            ps.setInt(4, c.getQuantityInStock());
            ps.setInt(5, c.getReleaseYear());
            ps.setBoolean(6, c.isDiscontinued());
            ps.setString(7, c.getBrand());
            ps.setString(8, c.getConsoleCode());

            ps.executeUpdate();
        }
    }

    public void delete(String consoleCode) throws SQLException {
        String sql = "DELETE FROM console WHERE console_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, consoleCode);
            ps.executeUpdate();
        }
    }

    public Console getById(String consoleCode) throws SQLException {
        String sql = "SELECT * FROM console WHERE console_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, consoleCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toConsole(rs);
                }
            }
        }

        return null;
    }

    public List<Console> listAll() throws SQLException {
        String sql = "SELECT * FROM console "
                   + "ORDER BY release_year ASC, console_code ASC";

        List<Console> consoles = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                consoles.add(toConsole(rs));
            }
        }

        return consoles;
    }

    public List<Console> listDiscontinued() throws SQLException {
        String sql = "SELECT * FROM console WHERE discontinued = TRUE "
                   + "ORDER BY release_year ASC, console_code ASC";

        List<Console> consoles = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                consoles.add(toConsole(rs));
            }
        }

        return consoles;
    }
}
