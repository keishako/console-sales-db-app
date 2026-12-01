import ui.MainMenu;

import db.DBConnection;
import java.awt.*;
import java.sql.Connection;
import javax.swing.*;
import javax.swing.plaf.ColorUIResource;

public class Main {
    public static void main(String[] args) {
        // hide focus box around buttons
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));

        // test database connection
        try(Connection conn = DBConnection.getConnection()) {
            if(conn.isValid(2))     // make sure database connection works
                System.out.println("Connected!");
        } catch(Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    } 
}
