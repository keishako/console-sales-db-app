package model;

public class Game {
    private String gameCode;
    private String gameTitle;
    private String consoleCode;
    private double price;
    private int quantityInStock;
    private boolean discontinued;

    public Game(String gameCode, String gameTitle, String consoleCode, 
                double price, int quantityInStock, boolean discontinued) {
        this.gameCode = gameCode;
        this.gameTitle = gameTitle;
        this.consoleCode = consoleCode;
        this.price = price;
        this.quantityInStock = quantityInStock;
        this.discontinued = discontinued;
    }

    public String getGameCode() {
        return gameCode;
    }

    public void setGameCode(String gameCode) {
        this.gameCode = gameCode;
    }

    public String getGameTitle() {
        return gameTitle;
    }

    public void setGameTitle(String gameTitle) {
        this.gameTitle = gameTitle;
    }

    public String getConsoleCode() {
        return consoleCode;
    }

    public void setConsoleCode(String consoleCode) {
        this.consoleCode = consoleCode;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public void setQuantityInStock(int quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public boolean isDiscontinued() {
        return discontinued;
    }

    public void setDiscontinued(boolean discontinued) {
        this.discontinued = discontinued;
    }
}
