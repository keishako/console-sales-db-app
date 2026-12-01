package ui.records;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.SalesRepDAO;
import model.SalesRep;

public class SalesRepScreen extends JFrame {
    private static final String ALL = "All statuses";

    private final SalesRepDAO salesRepDao = new SalesRepDAO();

    private final JComboBox<String> filterBox = new JComboBox<>(
        new String[] {ALL, "Active", "Inactive"}
    );
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"ID", "Last Name", "First Name", "Assigned Brand", "Date Hired", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

    public SalesRepScreen() {
        setTitle("Sales Representative Records");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // top - filter
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by status:"));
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
        addButton.addActionListener(e -> addSalesRep());
        updateButton.addActionListener(e -> updateSalesRep());
        deleteButton.addActionListener(e -> deleteSalesRep());
        viewButton.addActionListener(e -> viewSalesRep());
        backButton.addActionListener(e -> dispose());

        loadTable();
    }

    // reloads the table on the selected status filter
    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            String selected = (String) filterBox.getSelectedItem();
            List<SalesRep> reps;
            if (selected == null || selected.equals(ALL)) {
                reps = salesRepDao.listAll();
            } else {
                reps = salesRepDao.listByStatus(selected);
            }

            for (SalesRep sr : reps) {
                tableModel.addRow(new Object[] {
                    sr.getSalesRepId(),
                    sr.getLastName(),
                    sr.getFirstName(),
                    sr.getAssignedBrand(),
                    sr.getDateHired(),
                    sr.getActivityStatus()
                });
            }
        } catch (SQLException e) {
            showError("Could not load sales reps: " + e.getMessage());
        }
    }

    // add
    private void addSalesRep() {
        SalesRep sr = showForm(null);
        if (sr == null) return;
        try {
            salesRepDao.add(sr);
            JOptionPane.showMessageDialog(this, "Sales rep added!");
            loadTable();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("Sales rep ID " + sr.getSalesRepId() + " already exists.");
        } catch (SQLException e) {
            showError("Could not add sales rep: " + e.getMessage());
        }
    }

    // update
    private void updateSalesRep() {
        String id = getSelectedId();
        if (id == null) return;
        try {
            SalesRep existing = salesRepDao.getById(id);
            if(existing == null) {
                showError("Sales rep not found.");
                return;
            }
            SalesRep sr = showForm(existing);
            if (sr == null) return;
            salesRepDao.update(sr);
            JOptionPane.showMessageDialog(this, "Sales rep updated!");
            loadTable();
        } catch (SQLException e) {
            showError("Could not update sales rep: " + e.getMessage());
        }
    }

    // delete
    private void deleteSalesRep() {
        String id = getSelectedId();
        if (id == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete " + id + "?",
                                                   "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            salesRepDao.delete(id);
            JOptionPane.showMessageDialog(this, "Sales rep deleted!");
            loadTable();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("This sales rep has sales records and cannot be deleted.\nMark them as Inactive instead.");
        } catch (SQLException e) {
            showError("Could not delete sales rep: " + e.getMessage());
        }
    }

    // view
    private void viewSalesRep() {
        String id = getSelectedId();
        if (id == null) return;
        try {
            SalesRep sr = salesRepDao.getById(id);
            if (sr == null) {
                showError("Sales rep not found.");
                return;
            }
            String details = "ID: " + sr.getSalesRepId()
                           + "\nLast Name: " + sr.getLastName()
                           + "\nFirst Name: " + sr.getFirstName()
                           + "\nAssigned Brand: " + sr.getAssignedBrand()
                           + "\nDate Hired: " + sr.getDateHired()
                           + "\nStatus: " + sr.getActivityStatus();
            JOptionPane.showMessageDialog(this, details, "Sales Rep Details", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            showError("Could not load sales rep: " + e.getMessage());
        }
    }

    // form used by add and update
    // existing == null -> Add (empty form), otherwise -> Update
    private SalesRep showForm(SalesRep existing) {
        JTextField idField = new JTextField(10);
        JTextField lastNameField = new JTextField(20);
        JTextField firstNameField = new JTextField(20);
        JComboBox<String> brandBox = new JComboBox<>(new String[] {"PlayStation", "Xbox", "Nintendo"});
        JTextField dateHiredField = new JTextField(10); // YYYY-MM-DD
        JComboBox<String> statusBox = new JComboBox<>(new String[] {"Active", "Inactive"});

        if (existing != null) {
            idField.setText(existing.getSalesRepId());
            idField.setEditable(false); // primary key can't be changed
            lastNameField.setText(existing.getLastName());
            firstNameField.setText(existing.getFirstName());
            brandBox.setSelectedItem(existing.getAssignedBrand());
            dateHiredField.setText(existing.getDateHired());
            statusBox.setSelectedItem(existing.getActivityStatus());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Sales Rep ID:"));
        form.add(idField);
        form.add(new JLabel("Last Name:"));
        form.add(lastNameField);
        form.add(new JLabel("First Name:"));
        form.add(firstNameField);
        form.add(new JLabel("Assigned Brand:"));
        form.add(brandBox);
        form.add(new JLabel("Date Hired (YYYY-MM-DD):"));
        form.add(dateHiredField);
        form.add(new JLabel("Activity Status:"));
        form.add(statusBox);

        String title = (existing == null) ? "Add Sales Rep" : "Update Sales Rep";
        int result = JOptionPane.showConfirmDialog(this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return null;

        // input checks
        String id = idField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String dateHired = dateHiredField.getText().trim();

        if (id.isEmpty() || lastName.isEmpty() || firstName.isEmpty() || dateHired.isEmpty()) {
            showError("All fields are required.");
            return null;
        }
        if (id.length() > 10) {
            showError("Sales Rep ID must be at most 10 characters.");
            return null;
        }

        try{
            java.time.LocalDate.parse(dateHired);
        } catch(java.time.format.DateTimeParseException e) {
            showError("Date hired must be in YYYY-MM-DD format (e.g. 2026-12-01).");
            return null;
        }

        return new SalesRep(
            id,
            lastName,
            firstName,
            (String) brandBox.getSelectedItem(),
            dateHired,
            (String) statusBox.getSelectedItem()
        );
    }

    private String getSelectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a sales rep from the table first.");
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalesRepScreen().setVisible(true));
    }
}