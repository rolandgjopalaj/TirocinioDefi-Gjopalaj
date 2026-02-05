package tirocinio;

public abstract class Asset {
    protected String symbol;
    protected String address;
    protected double price;

    public Asset(String symbol, String address, double price) {
        this.symbol = symbol;
        this.address = address;
        this.price = price;
    }

    protected String getSymbol() {return this.symbol;}
    protected String getAddress() {return this.address;}
    protected double getPrice() {return this.price;}

    protected void setSymbol(String symbol) {this.symbol = symbol;}
    protected void setAddress(String address) {this.address = address;}
    protected void setPrice(double price) {this.price = price;}

    public abstract String toString();
}