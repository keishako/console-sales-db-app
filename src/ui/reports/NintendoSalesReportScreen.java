
package ui.reports;

import dao.ReportDAO;
import model.ConsoleSalesRow;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class NintendoSalesReportScreen extends JFrame {

    private final ReportDAO reportDAO = new ReportDAO();

    private final JComboBox<Integer> yearBox = new JComboBox<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{
            "Console Code",
            "Console Name",
            "Brand",
            "Stock",
            "Transactions",
            "Units Sold",
            "Total Sales",
            "Average Sales"
        }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);

    private final JLabel totalSalesLabel = new JLabel("Total Sales: ₱0.00");
    private final JLabel unitsSoldLabel = new JLabel("Total Units Sold: 0");

    private final NumberFormat currencyFormat =
        NumberFormat.getCurrencyInstance(new Locale("en", "PH"));

    public NintendoSalesReportScreen() {
        setTitle("Yearly Nintendo Sales Report per Console");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadYears();
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panel.add(new JLabel("Select Year:"));
        panel.add(yearBox);

        JButton refreshButton = new JButton("Generate Report");
        refreshButton.addActionListener(e -> loadReport());

        panel.add(refreshButton);

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryPanel.add(totalSalesLabel);
        summaryPanel.add(unitsSoldLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> dispose());

        buttonPanel.add(backButton);

        panel.add(summaryPanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadYears() {
        try {
            List<Integer> years = reportDAO.listYears();

            yearBox.removeAllItems();

            for (Integer year : years) {
                yearBox.addItem(year);
            }

            if (yearBox.getItemCount() > 0) {
                yearBox.setSelectedIndex(yearBox.getItemCount() - 1);
                loadReport();
            } else {
                tableModel.setRowCount(0);
                totalSalesLabel.setText("Total Sales: ₱0.00");
                unitsSoldLabel.setText("Total Units Sold: 0");

                JOptionPane.showMessageDialog(
                    this,
                    "No sales transaction years found.",
                    "Nintendo Sales Report",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException e) {
            showError("Unable to load available years: " + e.getMessage());
        }
    }

    private void loadReport() {
        Integer selectedYear = (Integer) yearBox.getSelectedItem();

        if (selectedYear == null) {
            return;
        }

        tableModel.setRowCount(0);

        double totalSales = 0;
        int totalUnitsSold = 0;

        try {
            List<ConsoleSalesRow> rows =
                reportDAO.getBrandSalesReport("Nintendo", selectedYear);

            for (ConsoleSalesRow row : rows) {

                tableModel.addRow(new Object[]{
                    row.getConsoleCode(),
                    row.getConsoleName(),
                    row.getBrand(),
                    row.getQuantityInStock(),
                    row.getNumberOfTransactions(),
                    row.getUnitsSold(),
                    currencyFormat.format(row.getTotalSales()),
                    currencyFormat.format(row.getAverageSales())
                });

                totalSales += row.getTotalSales();
                totalUnitsSold += row.getUnitsSold();
            }

            totalSalesLabel.setText(
                "Total Sales: " + currencyFormat.format(totalSales)
            );

            unitsSoldLabel.setText(
                "Total Units Sold: " + totalUnitsSold
            );

        } catch (SQLException e) {
            showError("Unable to generate Nintendo sales report: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Report Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new NintendoSalesReportScreen().setVisible(true)
        );
    }
}