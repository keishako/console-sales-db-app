package dao;

import db.DBConnection;
import model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    // helper function: turns one database row into a Customer object
    private Customer toCustomer(ResultSet rs) throws SQLException {
        return new Customer(
            rs.getString("customer_number"),
            rs.getString("last_name"),
            rs.getString("first_name"),
            rs.getString("address"),
            rs.getString("city")
        );
    }

    // ADD a customer
    public void add(Customer c) throws SQLException {
        String sql = "INSERT INTO customer (customer_number, last_name, first_name, address, city)"
                    + " VALUES(?, ?, ?, ?, ?)";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getCustomerNumber());
                ps.setString(2, c.getLastName());
                ps.setString(3, c.getFirstName());
                ps.setString(4, c.getAddress());
                ps.setString(5, c.getCity());
                ps.executeUpdate();
            }
    }

    // UPDATE an existing customer (based on its customer_number)
    public void update(Customer c) throws SQLException {
        String sql = "UPDATE customer SET last_name = ?, first_name = ?, address = ?, city = ?"
                     + " WHERE customer_number = ?";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getLastName());
                ps.setString(2, c.getFirstName());
                ps.setString(3, c.getAddress());
                ps.setString(4, c.getCity());
                ps.setString(5, c.getCustomerNumber());
                ps.executeUpdate();
            }
    }

    // DELETE a customer by its number
    public void delete(String customerNumber) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_number = ?";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, customerNumber);
                ps.executeUpdate();
            }
    }

    // VIEW one specific customer (if not found, return null)
    public Customer getById(String customerNumber) throws SQLException {
        String sql = "SELECT * FROM customer WHERE customer_number = ?";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, customerNumber);
                try(ResultSet rs = ps.executeQuery()) {
                    if(rs.next()) {
                        return toCustomer(rs);
                    }
                }
            }
        return null;
    }

    // LIST all customers
    public List<Customer> listAll() throws SQLException {
        String sql = "SELECT * FROM customer ORDER BY customer_number";
        List<Customer> customers = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    customers.add(toCustomer(rs));
                }
            }

        return customers;
    }

    // FILTER: list customers living in a selected city
    public List<Customer> listByCity(String city) throws SQLException {
        String sql = "SELECT * FROM customer WHERE city = ? ORDER BY customer_number";
        List<Customer> customers = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, city);
                try(ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        customers.add(toCustomer(rs));
                    }
                }
            }

        return customers;
    }

    // for city dropdown (every city that has customers)
    public List<String> listCities() throws SQLException {
        String sql = "SELECT DISTINCT city FROM customer ORDER BY city";
        List<String> cities = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    cities.add(rs.getString("city"));
                }
            }

        return cities;
    }

}
