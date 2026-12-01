package ui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

import ui.records.ConsoleScreen;
import ui.records.CustomerScreen;
import ui.records.GameScreen;
import ui.records.SalesRepScreen;
import ui.records.SalesTransactionScreen;
import ui.reports.AverageSalesReportScreen;
import ui.reports.NintendoSalesReportScreen;
import ui.reports.PlayStationSalesReportScreen;
import ui.reports.XboxSalesReportScreen;

public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Console Sales");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // two panels side by side: Records (left) and Reports (right)
        JPanel outer = new JPanel(new GridLayout(1, 2, 30, 0));
        outer.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        outer.add(buildRecordsPanel());
        outer.add(buildReportsPanel());

        add(outer);
    }

    // left panel - record screens
    private JPanel buildRecordsPanel() {
        JPanel panel = createTitledPanel("Records");

        JButton consoleButton = new JButton("Console");
        JButton customerButton = new JButton("Customer");
        JButton salesRepButton = new JButton("Sales Rep");
        JButton gameButton = new JButton("Game");
        JButton salesTransactionButton = new JButton("Sales Transaction");

        panel.add(consoleButton);
        panel.add(customerButton);
        panel.add(salesRepButton);
        panel.add(gameButton);
        panel.add(salesTransactionButton);

        // each button opens its screen in a new window (the screens only close themselves,
        // so the main menu stays open)
        consoleButton.addActionListener(e -> new ConsoleScreen().setVisible(true));
        customerButton.addActionListener(e -> new CustomerScreen().setVisible(true));
        salesRepButton.addActionListener(e -> new SalesRepScreen().setVisible(true));
        gameButton.addActionListener(e -> new GameScreen().setVisible(true));
        salesTransactionButton.addActionListener(e -> new SalesTransactionScreen().setVisible(true));

        return panel;
    }

    // right panel - report screens
    private JPanel buildReportsPanel() {
        JPanel panel = createTitledPanel("Reports");

        JButton xboxButton = new JButton("Xbox sales");
        JButton playStationButton = new JButton("PlayStation sales");
        JButton nintendoButton = new JButton("Nintendo sales");
        JButton averageButton = new JButton("Average sales");

        panel.add(xboxButton);
        panel.add(playStationButton);
        panel.add(nintendoButton);
        panel.add(averageButton);

        // each button opens its report in a new window
        xboxButton.addActionListener(e -> new XboxSalesReportScreen().setVisible(true));
        playStationButton.addActionListener(e -> new PlayStationSalesReportScreen().setVisible(true));
        nintendoButton.addActionListener(e -> new NintendoSalesReportScreen().setVisible(true));
        averageButton.addActionListener(e -> new AverageSalesReportScreen().setVisible(true));

        return panel;
    }

    // bordered panel with a centered title; 5 rows so both panels line up (Reports has 4 buttons)
    private JPanel createTitledPanel(String title) {
        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLACK, 2), title);
        border.setTitleJustification(TitledBorder.CENTER);
        panel.setBorder(BorderFactory.createCompoundBorder(
            border, BorderFactory.createEmptyBorder(10, 15, 15, 15)));
        return panel;
    }
}