
package model;

public class Console {
    private String consoleCode;
    private String consoleName;
    private String description;
    private double unitPrice;
    private int quantityInStock;
    private int releaseYear;
    private boolean discontinued;
    private String brand;

    public Console(String consoleCode, String consoleName, String description,
                   double unitPrice, int quantityInStock, int releaseYear,
                   boolean discontinued, String brand) {
        this.consoleCode = consoleCode;
        this.consoleName = consoleName;
        this.description = description;
        this.unitPrice = unitPrice;
        this.quantityInStock = quantityInStock;
        this.releaseYear = releaseYear;
        this.discontinued = discontinued;
        this.brand = brand;
    }

    public String getConsoleCode() { return consoleCode; }
    public void setConsoleCode(String consoleCode) { this.consoleCode = consoleCode; }

    public String getConsoleName() { return consoleName; }
    public void setConsoleName(String consoleName) { this.consoleName = consoleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(int quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public boolean isDiscontinued() { return discontinued; }
    public void setDiscontinued(boolean discontinued) {
        this.discontinued = discontinued;
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
}