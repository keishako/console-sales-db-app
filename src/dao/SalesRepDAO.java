package dao;

import db.DBConnection;
import model.SalesRep;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesRepDAO {

    // helper function: turns one database row into a SalesRep object
    private SalesRep toSalesRep(ResultSet rs) throws SQLException {
        return new SalesRep(
            rs.getString("sales_rep_id"),
            rs.getString("last_name"),
            rs.getString("first_name"),
            rs.getString("assigned_brand"),
            rs.getString("date_hired"),
            rs.getString("activity_status")
        );
    }

    // ADD a sales rep
    public void add(SalesRep sr) throws SQLException {
        String sql = "INSERT INTO sales_rep (sales_rep_id, last_name, first_name, assigned_brand, date_hired, activity_status)"
                   + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sr.getSalesRepId());
            ps.setString(2, sr.getLastName());
            ps.setString(3, sr.getFirstName());
            ps.setString(4, sr.getAssignedBrand());
            ps.setString(5, sr.getDateHired());
            ps.setString(6, sr.getActivityStatus());
            ps.executeUpdate();
        }
    }

    // UPDATE an existing sales rep (based on sales_rep_id)
    public void update(SalesRep sr) throws SQLException {
        String sql = "UPDATE sales_rep SET last_name = ?, first_name = ?, assigned_brand = ?, date_hired = ?, activity_status = ?"
                   + " WHERE sales_rep_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sr.getLastName());
            ps.setString(2, sr.getFirstName());
            ps.setString(3, sr.getAssignedBrand());
            ps.setString(4, sr.getDateHired());
            ps.setString(5, sr.getActivityStatus());
            ps.setString(6, sr.getSalesRepId());
            ps.executeUpdate();
        }
    }

    // DELETE a sales rep by ID
    public void delete(String salesRepId) throws SQLException {
        String sql = "DELETE FROM sales_rep WHERE sales_rep_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, salesRepId);
            ps.executeUpdate();
        }
    }

    // VIEW one specific sales rep (if not found, return null)
    public SalesRep getById(String salesRepId) throws SQLException {
        String sql = "SELECT * FROM sales_rep WHERE sales_rep_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, salesRepId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { 
                    return toSalesRep(rs);
                }
            }
        }
        return null;
    }

    // LIST all sales reps
    public List<SalesRep> listAll() throws SQLException {
        String sql = "SELECT * FROM sales_rep ORDER BY sales_rep_id";
        List<SalesRep> reps = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                reps.add(toSalesRep(rs));
            }
        }
        return reps;
    }

    // FILTER: list sales reps by activity status ("Active" or "Inactive")
    public List<SalesRep> listByStatus(String activityStatus) throws SQLException {
        String sql = "SELECT * FROM sales_rep WHERE activity_status = ? ORDER BY sales_rep_id";
        List<SalesRep> reps = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, activityStatus);
                try(ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        reps.add(toSalesRep(rs));
                    }
                }
        }
        return reps;
    }
}