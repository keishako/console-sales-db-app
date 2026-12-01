package ui.records;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ConsoleDAO;
import dao.GameDAO;
import model.Console;
import model.Game;

public class GameScreen extends JFrame {
    private static final String ALL = "All consoles";

    // assuming ConoleDAO.java is already finished
    private final ConsoleDAO consoleDao = new ConsoleDAO();
    private final GameDAO gameDao = new GameDAO();

    private final JComboBox<String> filterBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"Code", "Title", "Console", "Price", "Stock", "Discontinued"}, 0) {
        @Override 
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    
    private final JTable table = new JTable(tableModel);
    public GameScreen() {
        setTitle("Game Records");
        setSize(1000, 700);         // temporary, will change when MainMenu is finished
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);     // close only this window, not whole app

        // top - filter
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by console:"));
        top.add(filterBox);

        // middle - table
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane middle = new JScrollPane(table);

        // bottom - buttons
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton viewButton = new JButton("View");
        JButton backButton = new JButton("Back");

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottom.add(addButton);
        bottom.add(updateButton);
        bottom.add(deleteButton);
        bottom.add(viewButton);
        bottom.add(backButton);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // filter and button controls
        filterBox.addActionListener(e -> loadTable());
        addButton.addActionListener(e -> addGame());
        updateButton.addActionListener(e -> updateGame());
        deleteButton.addActionListener(e -> deleteGame());
        viewButton.addActionListener(e -> viewGame());
        backButton.addActionListener(e -> dispose());

        loadFilter();
        loadTable();
    }

    // filter dropdown ("All consoles" + every console code)
    private void loadFilter() {
        filterBox.addItem(ALL);
        try {
            for(Console c : consoleDao.listAll()) {         // assuming consoleDAO.java is done
                filterBox.addItem(c.getConsoleCode());
            }
        } catch(SQLException e) {
            showError("Could not load consoles: " + e.getMessage());
        }
    }

    // reloads the table on the selected filter
    private void loadTable() {
        tableModel.setRowCount(0);      //clear old
        try {
            String selected = (String) filterBox.getSelectedItem();
            List<Game> games;
            if(selected == null || selected.equals(ALL))
                games = gameDao.listAll();
            else
                games = gameDao.listByConsole(selected);

            for(Game g: games) {
                String discontinuedText;
                if(g.isDiscontinued())
                    discontinuedText = "Yes";
                else
                    discontinuedText = "No";

                tableModel.addRow(new Object[] {
                    g.getGameCode(),
                    g.getGameTitle(),
                    g.getConsoleCode(),
                    g.getPrice(),
                    g.getQuantityInStock(),
                    discontinuedText
                });
            }
        } catch(SQLException e) {
            showError("Could not load games: " + e.getMessage());
        }
    }

    // add
    private void addGame() {
        Game g = showForm(null);
        if(g == null) return;   // cancelled / invalid input
        try {
            gameDao.add(g);
            JOptionPane.showMessageDialog(this, "Game added!");
            loadTable();
        } catch(SQLIntegrityConstraintViolationException e) {
            showError("Game code " + g.getGameCode() + " already exists.");
        } catch(SQLException e) {
            showError("Could not add game: " + e.getMessage());
        }
    }

    // update
    private void updateGame() {
        String code = getSelectedCode();
        if(code == null) return;
        try {
            Game existing = gameDao.getById(code);
            if(existing == null) {
                showError("Game not found.");
                return;
            }
            Game g = showForm(existing);
            if(g == null) return;
            gameDao.update(g);
            JOptionPane.showMessageDialog(this, "Game updated!");
            loadTable();
        } catch(SQLException e) {
            showError("Could not update game: " + e.getMessage());
        }
    }

    // delete
    private void deleteGame() {
        String code = getSelectedCode();
        if(code == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete " + code + "?",
                                                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if(answer != JOptionPane.YES_OPTION) return;
        try {
            gameDao.delete(code);
            JOptionPane.showMessageDialog(this, "Game deleted!");
            loadTable();
        } catch(SQLIntegrityConstraintViolationException e) {
            showError("This game has sales records and cannot be deleted.\n" + "Mark it as discontinued instead.");
        } catch(SQLException e) {
            showError("Could not delete game: " + e.getMessage());
        }
    }

    // view
    private void viewGame() {
        String code = getSelectedCode();
        if(code == null) return;
        try {
            Game g = gameDao.getById(code);
            if(g == null) {
                showError("Game not found.");
                return;
            }
            String discontinuedText;
            if(g.isDiscontinued()) 
                discontinuedText = "Yes";
            else
                discontinuedText = "No";

            String details = "Code: " + g.getGameCode() 
                            + "\nTitle: " + g.getGameTitle()
                            + "\nConsole: " + g.getConsoleCode()
                            + "\nPrice: " + g.getPrice()
                            + "\nStock: " + g.getQuantityInStock()
                            + "\nDiscontinued: " + discontinuedText;
            JOptionPane.showMessageDialog(this, details, "Game Details", JOptionPane.INFORMATION_MESSAGE);
        } catch(SQLException e) {
            showError("Could not load game: " + e.getMessage());
        }
    }

    // form used by add and update
    // existing == null -> Add (empty form), otherwise -> Update
    private Game showForm(Game existing) {
        JTextField codeField = new JTextField(10);
        JTextField titleField = new JTextField(20);
        JComboBox<String> consoleBox = new JComboBox<>();
        JTextField priceField = new JTextField(10);
        JTextField stockField = new JTextField(10);
        JCheckBox discontinuedBox = new JCheckBox("Discontinued");

        try{
            for(Console c : consoleDao.listAll()) {         // assuming consoleDAO.java is done
                consoleBox.addItem(c.getConsoleCode());
            }       
        } catch(SQLException e) {
            showError("Could not load consoles: " + e.getMessage());
            return null;
        }

        if(existing != null) {
            codeField.setText(existing.getGameCode());
            codeField.setEditable(false);       // primary key cant be changed
            titleField.setText(existing.getGameTitle());
            consoleBox.setSelectedItem(existing.getConsoleCode());
            priceField.setText(String.valueOf((existing.getPrice())));
            stockField.setText(String.valueOf((existing.getQuantityInStock())));
            discontinuedBox.setSelected((existing.isDiscontinued()));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Game code:"));
        form.add(codeField);

        form.add(new JLabel("Title:"));
        form.add(titleField);

        form.add(new JLabel("Console:"));
        form.add(consoleBox);

        form.add(new JLabel("Price:"));
        form.add(priceField);

        form.add(new JLabel("Stock:"));
        form.add(stockField);

        form.add(new JLabel(""));
        form.add(discontinuedBox);

        String title;
        if(existing == null)
            title = "Add Game";
        else
            title = "Update Game";

        int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result != JOptionPane.OK_OPTION) return null;

        // input checks
        String code = codeField.getText().trim();
        String gameTitle = titleField.getText().trim();
        if(code.isEmpty() || gameTitle.isEmpty()) {
            showError("Game code and title are required.");
            return null;
        }
        if(code.length() > 10) {
            showError("Game code must be at most 10 characters.");
            return null;
        }

        double price;
        int stock;
        try {
            price = Double.parseDouble(priceField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
        } catch(NumberFormatException e) {
            showError("Price must be a number and stock must be a whole number.");
            return null;
        }

        if(price < 0 || stock < 0) {
            showError("Price and stock cannot be negative.");
            return null;
        }

        return new Game(code, gameTitle, (String) consoleBox.getSelectedItem(), price, stock, discontinuedBox.isSelected());
    }

    // returns the code of the selected row or shows a message if nothing is selected
    private String getSelectedCode() {
        int row = table.getSelectedRow();
        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a game from the table first.");
            return null;
        }

        return (String) tableModel.getValueAt(row, 0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // temporary screen testing (WILL REMOVE WHEN MAIN MENU IS FINISH)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameScreen().setVisible(true));
    }

}
