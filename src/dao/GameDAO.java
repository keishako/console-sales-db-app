package dao;

import db.DBConnection;
import model.Game;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GameDAO {
    // helper function: turns one database row into a Game object
    private Game toGame(ResultSet rs) throws SQLException {
        return new Game(
            rs.getString("game_code"),
            rs.getString("game_title"),
            rs.getString("console_code"),
            rs.getDouble("price"),
            rs.getInt("quantity_in_stock"),
            rs.getBoolean("discontinued")
        );
    }

    // ADD a game
    public void add(Game g) throws SQLException {
        String sql = "INSERT INTO game (game_code, game_title, console_code, price, quantity_in_stock, discontinued)"
                    + " VALUES(?, ?, ?, ?, ?, ?)";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, g.getGameCode());
                ps.setString(2, g.getGameTitle());
                ps.setString(3, g.getConsoleCode());
                ps.setDouble(4, g.getPrice());
                ps.setInt(5, g.getQuantityInStock());
                ps.setBoolean(6, g.isDiscontinued());
                ps.executeUpdate();
            }
    }

    // UPDATE an existing game (based on its game_code)
    public void update(Game g) throws SQLException {
        String sql = "UPDATE game SET game_title = ?, console_code = ?, price = ?, quantity_in_stock = ?, discontinued = ?" 
                     + " WHERE game_code = ?";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, g.getGameTitle());
                ps.setString(2, g.getConsoleCode());
                ps.setDouble(3, g.getPrice());
                ps.setInt(4, g.getQuantityInStock());
                ps.setBoolean(5, g.isDiscontinued());
                ps.setString(6, g.getGameCode());
                ps.executeUpdate();
            } 
    }

    // DELETE a game by its code
    public void delete(String gameCode) throws SQLException {
        String sql = "DELETE FROM game WHERE game_code = ?";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, gameCode);
                ps.executeUpdate();
            }
    }

    // VIEW one specific game (if not found, return null)
    public Game getById(String gameCode) throws SQLException {
        String sql = "SELECT * FROM game WHERE game_code = ?";
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, gameCode);
                try(ResultSet rs = ps.executeQuery()) {
                    if(rs.next()) {
                        return toGame(rs);
                    }
                }
            }
        return null;
    }

    // LIST all games
    public List<Game> listAll() throws SQLException {
        String sql = "SELECT * FROM game ORDER BY game_code";
        List<Game> games = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    games.add(toGame(rs));
                }
            }

        return games;
    }

    // FILTER: list games for a selected console
    public List<Game> listByConsole(String consoleCode) throws SQLException {
        String sql = "SELECT * FROM game WHERE console_code = ? ORDER BY game_code";
        List<Game> games = new ArrayList<>();
        try(Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, consoleCode);
                try(ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        games.add(toGame(rs));
                    }
                }
            }
        
        return games;
    }

}
