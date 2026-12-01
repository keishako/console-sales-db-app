package ui.records;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.*;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ConsoleDAO;
import dao.CustomerDAO;
import dao.GameDAO;
import dao.ReportDAO;
import dao.SalesRepDAO;
import dao.SalesTransactionDAO;
import model.Console;
import model.Customer;
import model.Game;
import model.SalesRep;
import model.SalesTransaction;

public class SalesTransactionScreen extends JFrame {
    private final SalesTransactionDAO transactionDao = new SalesTransactionDAO();
    private final ConsoleDAO consoleDao = new ConsoleDAO();
    private final CustomerDAO customerDao = new CustomerDAO();
    private final GameDAO gameDao = new GameDAO();
    private final SalesRepDAO salesRepDao = new SalesRepDAO();
    private final ReportDAO reportDao = new ReportDAO();        // reused for the list of years

    private final JComboBox<Integer> monthBox = new JComboBox<>();
    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"ID", "Date", "Customer", "Sales Rep", "Console", "Game", "Quantity", "Unit Price", "Status"}, 0) {
        @Override 
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    
    private final JTable table = new JTable(tableModel);

    public SalesTransactionScreen() {
        setTitle("Sales Transaction Records");
        setSize(1000, 700);        
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);    

        // top - filter (month + year)
        JButton filterButton = new JButton("Filter");
        JButton showAllButton = new JButton("Show all");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Month:"));
        top.add(monthBox);
        top.add(new JLabel("Year:"));
        top.add(yearBox);
        top.add(filterButton);
        top.add(showAllButton);

        // middle - table
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane middle = new JScrollPane(table);

        //bottom - buttons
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
        filterButton.addActionListener(e -> loadFiltered());
        showAllButton.addActionListener(e -> loadAll());
        addButton.addActionListener(e -> addTransaction());
        updateButton.addActionListener(e -> updateTransaction());
        deleteButton.addActionListener(e -> deleteTransaction());
        viewButton.addActionListener(e -> viewTransaction());
        backButton.addActionListener(e -> dispose());

        loadFilterOptions();
        loadAll();
    }

    // month dropdown (1-12) and year dropdown (years that have transactions)
    private void loadFilterOptions() {
        for(int month = 1; month <= 12; month++) {
            monthBox.addItem(month);
        }

        try{
            for(Integer year : reportDao.listYears()) {
                yearBox.addItem(year);
            }
        } catch(SQLException e) {
            showError("Could not load years: " + e.getMessage());
        }
    }

    // show every transaction
    private void loadAll() {
        tableModel.setRowCount(0);
        try {
            for(SalesTransaction t : transactionDao.listAll()) {
                addRow(t);
            }
        } catch(SQLException e) {
            showError("Could not load transactions: " + e.getMessage());
        }
    }

    // show only the selected month and year
    private void loadFiltered() {
        Integer month = (Integer) monthBox.getSelectedItem();
        Integer year = (Integer) yearBox.getSelectedItem();
        if(month == null || year == null) {
            showError("Please select a month and a year.");
            return;
        }

        tableModel.setRowCount(0);
        try{
            List<SalesTransaction> list = transactionDao.listByMonthYear(month, year);
            if(list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transactions in " + month + "/" + year + ".");
            }
            for(SalesTransaction t : list) {
                addRow(t);
            }
        } catch(SQLException e) {
            showError("Could not load transactions: " + e.getMessage());
        }
    }

    // adds one transaction to the table (show "" instead of null for the empty code)
    private void addRow(SalesTransaction t) {
        tableModel.addRow(new Object[] {
            t.getTransactionId(),
            t.getTransactionDate(),
            t.getCustomerNumber(),
            t.getSalesRepId(),
            blankIfNull(t.getConsoleCode()),
            blankIfNull(t.getGameCode()),
            t.getQuantitySold(),
            String.format("%,.2f", t.getActualSalePrice()),
            t.getTransactionStatus()
        });
    }

    private String blankIfNull(String value) {
        if(value == null) return "";
        else return value;
    }

    // add
    private void addTransaction() {
        SalesTransaction t = showForm(null);
        if(t == null) return;   // cancelled / invalid input
        try {
            transactionDao.add(t);
            JOptionPane.showMessageDialog(this, "Transaction added!");
            loadAll();
        } catch(SQLException e) {
            showError("Could not add transaction: " + e.getMessage());
        }
    }

    // update
    private void updateTransaction() {
        Integer id = getSelectedId();
        if(id == null) return;
        try {
            SalesTransaction existing = transactionDao.getById(id);
            if(existing == null) {
                showError("Transaction not found.");
                return;
            }
            SalesTransaction t = showForm(existing);
            if(t == null) return;
            transactionDao.update(t);
            JOptionPane.showMessageDialog(this, "Transaction updated!");
            loadAll();
        } catch(SQLException e) {
            showError("Could not update transaction: " + e.getMessage());
        }
    }

    // delete
    private void deleteTransaction() {
        Integer id = getSelectedId();
        if(id == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete transaction " + id + "?",
                                                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if(answer != JOptionPane.YES_OPTION) return;
        try {
            transactionDao.delete(id);
            JOptionPane.showMessageDialog(this, "Transaction deleted!");
            loadAll();
        } catch(SQLException e) {
            showError("Could not delete transaction: " + e.getMessage());
        }
    }

    // view
    private void viewTransaction() {
        Integer id = getSelectedId();
        if(id == null) return;
        try {
            SalesTransaction t = transactionDao.getById(id);
            if(t == null) {
                showError("Transaction not found.");
                return;
            }

            // show only the item that was sold (console OR game)
            String itemLine;
            if(t.getConsoleCode() != null) 
                itemLine = "Console: " + t.getConsoleCode();
            else
                itemLine = "Game: " + t.getGameCode();

            double total = t.getQuantitySold() * t.getActualSalePrice();
            String details = "Transaction ID: " + t.getTransactionId() 
                            + "\nDate: " + t.getTransactionDate()
                            + "\nCustomer: " + t.getCustomerNumber()
                            + "\nSales Rep: " + t.getSalesRepId()
                            + "\n" + itemLine
                            + "\nQuantity: " + t.getQuantitySold()
                            + "\nUnit Price: " + String.format("%,.2f", t.getActualSalePrice())
                            + "\nTotal: " + String.format("%,.2f", total)
                            + "\nStatus: " + t.getTransactionStatus();
            JOptionPane.showMessageDialog(this, details, "Transaction Details", JOptionPane.INFORMATION_MESSAGE);
        } catch(SQLException e) {
            showError("Could not load transaction: " + e.getMessage());
        }
    }

    // form used by add and update
    // existing == null -> Add (empty form), otherwise -> Update
    private SalesTransaction showForm(SalesTransaction existing) {
        JTextField idField = new JTextField(10);
        idField.setEditable(false);

        JTextField dateField = new JTextField(10);
        JComboBox<String> consoleBox = new JComboBox<>();
        JComboBox<String> customerBox = new JComboBox<>();
        JComboBox<String> gameBox = new JComboBox<>();
        JComboBox<String> salesRepBox = new JComboBox<>();
        JTextField quantityField = new JTextField(10);
        JTextField priceField = new JTextField(10);
        JComboBox<String> statusBox = new JComboBox<>(new String[] {"Completed", "Cancelled", "Refunded"});

        // console OR game (radio buttons so only one can be picked)
        JRadioButton consoleRadio = new JRadioButton("Console", true);
        JRadioButton gameRadio = new JRadioButton("Game");
        ButtonGroup itemTypeGroup = new ButtonGroup();
        JPanel itemTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        itemTypeGroup.add(consoleRadio);
        itemTypeGroup.add(gameRadio);
        itemTypePanel.add(consoleRadio);
        itemTypePanel.add(gameRadio);

        gameBox.setEnabled(false);      

        consoleRadio.addActionListener(e -> {
            consoleBox.setEnabled(true);
            gameBox.setEnabled(false);
        }); 

        gameRadio.addActionListener(e -> {
            consoleBox.setEnabled(false);
            gameBox.setEnabled(true);
        }); 

        // fill dropdowns with codes that exists
        try{
            for(Console c : consoleDao.listAll()) {
                consoleBox.addItem(c.getConsoleCode());
            }
            for(Customer c : customerDao.listAll()) {        
                customerBox.addItem(c.getCustomerNumber());
            }     
            for(Game g : gameDao.listAll()) {
                gameBox.addItem(g.getGameCode());
            }  
            for(SalesRep r : salesRepDao.listAll()) {
                salesRepBox.addItem(r.getSalesRepId());
            }
        } catch(SQLException e) {
            showError("Could not load form options: " + e.getMessage());
            return null;
        }

        if(existing != null) {
            idField.setText(String.valueOf(existing.getTransactionId()));
            dateField.setText(existing.getTransactionDate());
            customerBox.setSelectedItem(existing.getCustomerNumber());
            salesRepBox.setSelectedItem(existing.getSalesRepId());
            if(existing.getGameCode() != null) {
                gameRadio.setSelected(true);
                gameBox.setEnabled(true);
                consoleBox.setEnabled(false);
                gameBox.setSelectedItem(existing.getGameCode());
            } else {
                consoleBox.setSelectedItem(existing.getConsoleCode());
            }
            quantityField.setText(String.valueOf(existing.getQuantitySold()));
            priceField.setText(String.valueOf(existing.getActualSalePrice()));
            statusBox.setSelectedItem(existing.getTransactionStatus());
        } else {
            idField.setText("(assigned automatically)");
            dateField.setText(LocalDate.now().toString());      //default - today
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Transaction ID:"));
        form.add(idField);

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Customer:"));
        form.add(customerBox);

        form.add(new JLabel("Sales rep:"));
        form.add(salesRepBox);

        form.add(new JLabel("Item type:"));
        form.add(itemTypePanel);

        form.add(new JLabel("Console:"));
        form.add(consoleBox);

        form.add(new JLabel("Game:"));
        form.add(gameBox);

        form.add(new JLabel("Quantity:"));
        form.add(quantityField);

        form.add(new JLabel("Actual sale price (per unit):"));
        form.add(priceField);

        form.add(new JLabel("Status:"));
        form.add(statusBox);

        String title;
        if(existing == null)
            title = "Add Transaction";
        else
            title = "Update Transaction";

        int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result != JOptionPane.OK_OPTION) return null;

        // input checks
        // add -> 0, update -> keep existing id
        int id = 0;
        if(existing != null)
            id = existing.getTransactionId();

        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch(DateTimeException e) {
            showError("Date must be in YYYY-MM-DD format (e.g. 2026-12-01).");
            return null;
        }

        if(date.isAfter(LocalDate.now())) {
            showError("Date cannot be in the future.");
            return null;
        }

        String customer = (String) customerBox.getSelectedItem();
        String salesRep = (String) salesRepBox.getSelectedItem();

        if(customer == null || salesRep == null) {
            showError("Please select a customer and a sales rep");
            return null;
        }

        // console OR game, NEVER BOTH
        String consoleCode = null;
        String gameCode = null;
        if(consoleRadio.isSelected())
            consoleCode = (String) consoleBox.getSelectedItem();
        else
            gameCode = (String) gameBox.getSelectedItem();

        if(consoleCode == null && gameCode == null) {
            showError("Please select a console or a game");
            return null;
        }

        int quantity;
        double price;

        try{
            quantity = Integer.parseInt(quantityField.getText().trim());
            price = Double.parseDouble(priceField.getText().trim());
        } catch(NumberFormatException e) {
            showError("Quantity must be a whole number and price must be a number.");
            return null;
        }

        if(quantity <= 0) {
            showError("Quantity must be at least 1.");
            return null;
        }

        if(price < 0) {
            showError("Price cannot be negative.");
            return null;
        }

        return new SalesTransaction(id, date.toString(), customer, salesRep, consoleCode, gameCode, quantity, price, (String) statusBox.getSelectedItem());
    }

    // return id of the selected row or shows a message if nothing is selected
    private Integer getSelectedId() {
        int row = table.getSelectedRow();

        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction from the table first.");
            return null;
        }

        return (Integer) tableModel.getValueAt(row, 0);
    }


    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // temporary screen testing (WILL REMOVE WHEN MAIN MENU IS FINISH)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalesTransactionScreen().setVisible(true));
    }
}
