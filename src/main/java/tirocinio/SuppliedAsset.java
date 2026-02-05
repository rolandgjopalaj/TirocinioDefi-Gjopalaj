package tirocinio;


public class SuppliedAsset extends Asset {
    private double balance;
    private double collateralFactor;

    public SuppliedAsset(String symbol, String address, double price, double balance, double collateralFactor) {
        super(symbol, address,  price);
        this.balance = balance;
        this.collateralFactor = collateralFactor;
    }

    public double getBalance() {return balance;}
    public double getCollateralFactor() {return collateralFactor;}


    public void setBalance(double balance) {this.balance = balance;}
    public void setCollateralFactor(double collateralFactor) { this.collateralFactor = collateralFactor;}

    @Override
    public String toString(){
        return symbol + ", Price: $"+ String.format("%.2f",price) + ", Value: " + balance + ", Collateral Factor: " + collateralFactor;
    }
}
