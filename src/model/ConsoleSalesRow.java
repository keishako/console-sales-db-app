package model;

public class ConsoleSalesRow {
    private String consoleCode;
    private String consoleName;
    private String brand;
    private int quantityInStock;
    private int numberOfTransactions;
    private int unitsSold;
    private double totalSales;
    private double averageSales;

    public ConsoleSalesRow(String consoleCode, String consoleName, String brand, int quantityInStock,
                    int numberOfTransactions, int unitsSold, double totalSales, double averageSales) {
        this.consoleCode = consoleCode;
        this.consoleName = consoleName;
        this.brand = brand;
        this.quantityInStock = quantityInStock;
        this.numberOfTransactions = numberOfTransactions;
        this.unitsSold = unitsSold;
        this.totalSales = totalSales;
        this.averageSales = averageSales;
    }

    // getters only since report rows are read only

    public String getConsoleCode() {
        return consoleCode;
    }

    public String getConsoleName() {
        return consoleName;
    }

    public String getBrand() {
        return brand;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public int getNumberOfTransactions() {
        return numberOfTransactions;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public double getAverageSales() {
        return averageSales;
    }
    
}
