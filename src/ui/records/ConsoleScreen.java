
package ui.records;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ConsoleDAO;
import model.Console;

public class ConsoleScreen extends JFrame {

    private final ConsoleDAO consoleDao = new ConsoleDAO();

    private final JComboBox<String> filterBox = new JComboBox<>(new String[] {"All consoles", "Discontinued only"});
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"Code", "Name", "Brand", "Release Year",
                     "Price", "Stock", "Discontinued"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

    public ConsoleScreen() {
        setTitle("Console Records");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Show:"));
        top.add(filterBox);

        JPanel buttons = new JPanel();

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton viewButton = new JButton("View");
        JButton backButton = new JButton("Back");

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(viewButton);
        buttons.add(backButton);

        add(top, BorderLayout.NORTH);
        add(buttons, BorderLayout.SOUTH);

        filterBox.addActionListener(e -> loadTable());
        addButton.addActionListener(e -> addConsole());
        updateButton.addActionListener(e -> updateConsole());
        deleteButton.addActionListener(e -> deleteConsole());
        viewButton.addActionListener(e -> viewConsole());
        backButton.addActionListener(e -> dispose());

        loadTable();
    }

    private void loadTable() {
        tableModel.setRowCount(0);

        try {
            List<Console> consoles;

            if("Discontinued only".equals(filterBox.getSelectedItem()))
                consoles = consoleDao.listDiscontinued();
            else
                consoles = consoleDao.listAll();

            for (Console c : consoles) {
                tableModel.addRow(new Object[]{
                    c.getConsoleCode(),
                    c.getConsoleName(),
                    c.getBrand(),
                    c.getReleaseYear(),
                    c.getUnitPrice(),
                    c.getQuantityInStock(),
                    c.isDiscontinued() ? "Yes" : "No"
                });
            }

        } catch (SQLException e) {
            showError("Unable to load console records: " + e.getMessage());
        }
    }

    private void addConsole() {
        Console console = showForm(null);

        if (console == null) return;

        try {
            consoleDao.add(console);
            loadTable();
            JOptionPane.showMessageDialog(this, "Console added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            showError("Console code already exists.");

        } catch (SQLException e) {
            showError("Unable to add console: " + e.getMessage());
        }
    }

    private void updateConsole() {
        String code = getSelectedCode();

        if (code == null) return;

        try {
            Console existing = consoleDao.getById(code);

            if (existing == null) {
                showError("Console record not found.");
                return;
            }

            Console updated = showForm(existing);

            if (updated == null) return;

            consoleDao.update(updated);
            loadTable();

            JOptionPane.showMessageDialog(this, "Console updated successfully!");

        } catch (SQLException e) {
            showError("Unable to update console: " + e.getMessage());
        }
    }

    private void deleteConsole() {
        String code = getSelectedCode();

        if (code == null) return;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete console " + code + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            consoleDao.delete(code);
            loadTable();

            JOptionPane.showMessageDialog(this, "Console deleted successfully!");

        } catch(SQLIntegrityConstraintViolationException e) {
            showError("This console has games or sales records and cannot be deleted.\n" + "Mark it as discontinued instead.");
        } catch (SQLException e) {
            showError("Unable to delete console: " + e.getMessage());
        }
    }

    private void viewConsole() {
        String code = getSelectedCode();

        if (code == null) return;

        try {
            Console c = consoleDao.getById(code);

            if (c == null) {
                showError("Console record not found.");
                return;
            }

            String details =
                "Console Code: " + c.getConsoleCode()
                + "\nConsole Name: " + c.getConsoleName()
                + "\nDescription: " + c.getDescription()
                + "\nBrand: " + c.getBrand()
                + "\nRelease Year: " + c.getReleaseYear()
                + "\nUnit Price: " + c.getUnitPrice()
                + "\nQuantity in Stock: " + c.getQuantityInStock()
                + "\nDiscontinued: " + (c.isDiscontinued() ? "Yes" : "No");

            JOptionPane.showMessageDialog(this, details, "Console Details",
                                          JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            showError("Unable to view console: " + e.getMessage());
        }
    }

    private Console showForm(Console existing) {
        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        JTextField yearField = new JTextField();

        JComboBox<String> brandBox = new JComboBox<>(
            new String[]{"PlayStation", "Xbox", "Nintendo"}
        );

        JCheckBox discontinuedBox = new JCheckBox("Discontinued");

        if (existing != null) {
            codeField.setText(existing.getConsoleCode());
            codeField.setEditable(false);
            nameField.setText(existing.getConsoleName());
            descriptionField.setText(existing.getDescription());
            priceField.setText(String.valueOf(existing.getUnitPrice()));
            stockField.setText(String.valueOf(existing.getQuantityInStock()));
            yearField.setText(String.valueOf(existing.getReleaseYear()));
            brandBox.setSelectedItem(existing.getBrand());
            discontinuedBox.setSelected(existing.isDiscontinued());
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

        panel.add(new JLabel("Console Code:"));
        panel.add(codeField);
        panel.add(new JLabel("Console Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Description:"));
        panel.add(descriptionField);
        panel.add(new JLabel("Unit Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity in Stock:"));
        panel.add(stockField);
        panel.add(new JLabel("Release Year:"));
        panel.add(yearField);
        panel.add(new JLabel("Brand:"));
        panel.add(brandBox);
        panel.add(new JLabel("Status:"));
        panel.add(discontinuedBox);

        int result = JOptionPane.showConfirmDialog(
            this, panel, existing == null ? "Add Console" : "Update Console",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) return null;

        try {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();

            if (code.isEmpty() || name.isEmpty()) {
                throw new IllegalArgumentException("Code and name are required.");
            }

            if (code.length() > 10) {
                throw new IllegalArgumentException("Console code cannot exceed 10 characters.");
            }

            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            int year = Integer.parseInt(yearField.getText().trim());

            if (price < 0 || stock < 0) {
                throw new IllegalArgumentException("Price and stock cannot be negative.");
            }

            if (year < 1970 || year > 2155) {
                throw new IllegalArgumentException("Enter a valid release year (1970–2155).");
            }

            boolean discontinued = discontinuedBox.isSelected();

            if (discontinued) {
                stock = 0;
            }

            return new Console(
                code, name, description, price, stock, year,
                discontinued, (String) brandBox.getSelectedItem()
            );

        } catch (NumberFormatException e) {
            showError("Price, stock, and release year must be valid numbers.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }

        return null;
    }

    private String getSelectedCode() {
        int row = table.getSelectedRow();

        if (row == -1) {
            showError("Please select a console record first.");
            return null;
        }

        return tableModel.getValueAt(row, 0).toString();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "Error", JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConsoleScreen().setVisible(true));
    }
}


