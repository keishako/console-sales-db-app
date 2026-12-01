package model;

public class SalesTransaction {
    private int transactionId;
    private String transactionDate;
    private String customerNumber;
    private String salesRepId;
    private String consoleCode;
    private String gameCode;
    private int quantitySold;
    private double actualSalePrice;
    private String transactionStatus;

    public SalesTransaction(int transactionId, String transactionDate, String customerNumber,
                            String salesRepId, String consoleCode, String gameCode,
                            int quantitySold, double actualSalePrice, String transactionStatus) {
        this.transactionId = transactionId;
        this.transactionDate = transactionDate;
        this.customerNumber = customerNumber;
        this.salesRepId = salesRepId;
        this.consoleCode = consoleCode;
        this.gameCode = gameCode;
        this.quantitySold = quantitySold;
        this.actualSalePrice = actualSalePrice;
        this.transactionStatus = transactionStatus;
    }

    public int getTransactionId() {
        return this.transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getTransactionDate() {
        return this.transactionDate;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getCustomerNumber() {
        return this.customerNumber;
    }

    public void setCustomerNumber(String customerNumber) {
        this.customerNumber = customerNumber;
    }

    public String getSalesRepId() {
        return this.salesRepId;
    }

    public void setSalesRepId(String salesRepId) {
        this.salesRepId = salesRepId;
    }

    public String getConsoleCode() {
        return this.consoleCode;
    }

    public void setConsoleCode(String consoleCode) {
        this.consoleCode = consoleCode;
    }

    public String getGameCode() {
        return this.gameCode;
    }

    public void setGameCode(String gameCode) {
        this.gameCode = gameCode;
    }

    public int getQuantitySold() {
        return this.quantitySold;
    }

    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }

    public double getActualSalePrice() {
        return this.actualSalePrice;
    }

    public void setActualSalePrice(double actualSalePrice) {
        this.actualSalePrice = actualSalePrice;
    }

    public String getTransactionStatus() {
        return this.transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }
}