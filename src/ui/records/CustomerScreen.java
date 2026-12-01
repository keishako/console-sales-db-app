package ui.records;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.CustomerDAO;
import model.Customer;

public class CustomerScreen extends JFrame {
    private static final String ALL = "All cities";

    private final CustomerDAO customerDao = new CustomerDAO();

    private final JComboBox<String> filterBox = new JComboBox<>();
    private boolean loadingFilter = false;      // stops the dropdown from reloading the table while it is being refilled

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"Number", "Last Name", "First Name", "Address", "City"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

    public CustomerScreen() {
        setTitle("Customer Records");
        setSize(1000, 700);         // temporary, will change when MainMenu is finished
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);     // close only this window, not whole app

        // top - filter
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by city:"));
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
        filterBox.addActionListener(e -> {
            if(!loadingFilter) loadTable();
        });
        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        viewButton.addActionListener(e -> viewCustomer());
        backButton.addActionListener(e -> dispose());

        loadFilter();
        loadTable();
    }

    // filter dropdown ("All cities" + every city that has a customer)
    // keeps the current selection if that city still exists
    private void loadFilter() {
        Object previous = filterBox.getSelectedItem();
        loadingFilter = true;
        filterBox.removeAllItems();
        filterBox.addItem(ALL);
        try {
            Set<String> cities = new TreeSet<>();
            for(Customer c : customerDao.listAll()) {
                cities.add(c.getCity());
            }
            for(String city : cities) {
                filterBox.addItem(city);
            }
        } catch(SQLException e) {
            showError("Could not load cities: " + e.getMessage());
        }
        if(previous != null)
            filterBox.setSelectedItem(previous);
        loadingFilter = false;
    }

    // reloads the table on the selected filter
    private void loadTable() {
        tableModel.setRowCount(0);      // clear old
        try {
            String selected = (String) filterBox.getSelectedItem();
            List<Customer> customers;
            if(selected == null || selected.equals(ALL))
                customers = customerDao.listAll();
            else
                customers = customerDao.listByCity(selected);

            for(Customer c : customers) {
                tableModel.addRow(new Object[] {
                    c.getCustomerNumber(),
                    c.getLastName(),
                    c.getFirstName(),
                    c.getAddress(),
                    c.getCity()
                });
            }
        } catch(SQLException e) {
            showError("Could not load customers: " + e.getMessage());
        }
    }

    // add
    private void addCustomer() {
        Customer c = showForm(null);
        if(c == null) return;   // cancelled / invalid input
        try {
            customerDao.add(c);
            JOptionPane.showMessageDialog(this, "Customer added!");
            loadFilter();
            loadTable();
        } catch(SQLIntegrityConstraintViolationException e) {
            showError("Customer number " + c.getCustomerNumber() + " already exists.");
        } catch(SQLException e) {
            showError("Could not add customer: " + e.getMessage());
        }
    }

    // update
    private void updateCustomer() {
        String number = getSelectedNumber();
        if(number == null) return;
        try {
            Customer existing = customerDao.getById(number);
            if(existing == null) {
                showError("Customer not found.");
                return;
            }
            Customer c = showForm(existing);
            if(c == null) return;
            customerDao.update(c);
            JOptionPane.showMessageDialog(this, "Customer updated!");
            loadFilter();
            loadTable();
        } catch(SQLException e) {
            showError("Could not update customer: " + e.getMessage());
        }
    }

    // delete
    private void deleteCustomer() {
        String number = getSelectedNumber();
        if(number == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete " + number + "?",
                                                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if(answer != JOptionPane.YES_OPTION) return;
        try {
            customerDao.delete(number);
            JOptionPane.showMessageDialog(this, "Customer deleted!");
            loadFilter();
            loadTable();
        } catch(SQLIntegrityConstraintViolationException e) {
            showError("This customer has sales records and cannot be deleted.");
        } catch(SQLException e) {
            showError("Could not delete customer: " + e.getMessage());
        }
    }

    // view
    private void viewCustomer() {
        String number = getSelectedNumber();
        if(number == null) return;
        try {
            Customer c = customerDao.getById(number);
            if(c == null) {
                showError("Customer not found.");
                return;
            }
            String details = "Number: " + c.getCustomerNumber()
                            + "\nLast name: " + c.getLastName()
                            + "\nFirst name: " + c.getFirstName()
                            + "\nAddress: " + c.getAddress()
                            + "\nCity: " + c.getCity();
            JOptionPane.showMessageDialog(this, details, "Customer Details", JOptionPane.INFORMATION_MESSAGE);
        } catch(SQLException e) {
            showError("Could not load customer: " + e.getMessage());
        }
    }

    // form used by add and update
    // existing == null -> Add (empty form), otherwise -> Update
    private Customer showForm(Customer existing) {
        JTextField numberField = new JTextField(10);
        JTextField lastNameField = new JTextField(20);
        JTextField firstNameField = new JTextField(20);
        JTextField addressField = new JTextField(25);
        JTextField cityField = new JTextField(20);

        if(existing != null) {
            numberField.setText(existing.getCustomerNumber());
            numberField.setEditable(false);         // primary key cant be changed
            lastNameField.setText(existing.getLastName());
            firstNameField.setText(existing.getFirstName());
            addressField.setText(existing.getAddress());
            cityField.setText(existing.getCity());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Customer number:"));
        form.add(numberField);

        form.add(new JLabel("Last name:"));
        form.add(lastNameField);

        form.add(new JLabel("First name:"));
        form.add(firstNameField);

        form.add(new JLabel("Address:"));
        form.add(addressField);

        form.add(new JLabel("City:"));
        form.add(cityField);

        String title;
        if(existing == null)
            title = "Add Customer";
        else
            title = "Update Customer";

        int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if(result != JOptionPane.OK_OPTION) return null;

        // input checks
        String number = numberField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String address = addressField.getText().trim();
        String city = cityField.getText().trim();

        if(number.isEmpty() || lastName.isEmpty() || firstName.isEmpty() || address.isEmpty() || city.isEmpty()) {
            showError("All fields are required.");
            return null;
        }
        if(number.length() > 10) {
            showError("Customer number must be at most 10 characters.");
            return null;
        }
        if(lastName.length() > 50 || firstName.length() > 50 || city.length() > 50) {
            showError("Names and city must be at most 50 characters.");
            return null;
        }
        if(address.length() > 150) {
            showError("Address must be at most 150 characters.");
            return null;
        }

        return new Customer(number, lastName, firstName, address, city);
    }

    // returns the number of the selected row or shows a message if nothing is selected
    private String getSelectedNumber() {
        int row = table.getSelectedRow();
        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table first.");
            return null;
        }

        return (String) tableModel.getValueAt(row, 0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // temporary screen testing (WILL REMOVE WHEN MAIN MENU IS FINISH)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerScreen().setVisible(true));
    }

}