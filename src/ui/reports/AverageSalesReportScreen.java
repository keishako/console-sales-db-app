package ui.reports;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ReportDAO;
import model.ConsoleSalesRow;

public class AverageSalesReportScreen extends JFrame {
    private final ReportDAO reportDao = new ReportDAO();

    private final JComboBox<Integer> yearBox = new JComboBox<>();
    private final JLabel summaryLabel = new JLabel(" ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[] {"Console", "Brand", "Transactions", "Units Sold", "Total Sales", "Average per Transaction"}, 0) {
        @Override 
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

    public AverageSalesReportScreen() {
        setTitle("Yearly Average Sales Report per Console");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // top - year selection
        JButton generateButton = new JButton("Generate");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Select year:"));
        top.add(yearBox);
        top.add(generateButton);

        // middle - results table
        JScrollPane middle = new JScrollPane(table);

        // bottom - summary + back button
        JButton backButton = new JButton("Back");
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.add(summaryLabel, BorderLayout.WEST);
        buttonPanel.add(backButton);
        bottom.add(buttonPanel, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // button controls
        generateButton.addActionListener(e -> generateReport());
        backButton.addActionListener(e -> dispose());

        loadYears();
    }

    // year dropdown (only years that have transactions)
    private void loadYears() {
        try{
            for(Integer year : reportDao.listYears()) {
                yearBox.addItem(year);
            }
        } catch(SQLException e) {
            showError("Could not load years: " + e.getMessage());
        }
    }

    // runs the report for the selected year
    private void generateReport() {
        tableModel.setRowCount(0);      // clear old results
        summaryLabel.setText(" ");

        Integer year = (Integer) yearBox.getSelectedItem();
        if(year == null) {
            showError("There are no years to choose from.");
            return;
        }

        try{
            List<ConsoleSalesRow> rows = reportDao.getAverageSalesReport(year);
            if(rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No completed console sales in " + year + ".");
                return;
            }

            int totalTransactions = 0;
            int totalUnits = 0;
            double grandTotal = 0;

            for(ConsoleSalesRow r : rows) {
                tableModel.addRow(new Object[] {
                    r.getConsoleName(),
                    r.getBrand(),
                    r.getNumberOfTransactions(),
                    r.getUnitsSold(),
                    String.format("%,.2f", r.getTotalSales()),
                    String.format("%,.2f", r.getAverageSales())
                });
                
                totalTransactions += r.getNumberOfTransactions();
                totalUnits += r.getUnitsSold();
                grandTotal += r.getTotalSales();
            }

            summaryLabel.setText(" " + year + " totals: " + totalTransactions + " transactions, "
                                + totalUnits + " units, " + String.format("%,.2f", grandTotal) + " in sales");
        } catch(SQLException e) {
            showError("Could not generate report: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // temporary screen testing (WILL REMOVE WHEN MAIN MENU IS FINISH)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AverageSalesReportScreen().setVisible(true));
    }

}
