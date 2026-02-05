package tirocinio;


public class BorrowedAsset extends Asset {
    private double debt;

    public BorrowedAsset(String symbol, String address, double price, double debt) {
        super(symbol, address, price);
        this.debt = debt;
    }

    public double getDebt() { return debt; }

    public void setDebt(double debt) { this.debt = debt; }

    @Override
    public String toString(){
        return this.symbol + ", Price: $"+ String.format("%.2f",price) + ", Value: " + debt;
    }
}
