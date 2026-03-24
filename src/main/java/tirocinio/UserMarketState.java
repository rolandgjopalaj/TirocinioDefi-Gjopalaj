package tirocinio;

import java.util.List;

public class UserMarketState {
    private double healthFactor;
    private double totalCollateralBaseCF;
    private double totalCollateralBase;
    private double totalDebtBase;

    private List<SuppliedAsset> suppliedAssets;
    private List<BorrowedAsset> borrowedAssets;

    public UserMarketState(double healthFactor, double totalCollateralBaseCF, double totalCollateralBase, double totalDebtBase, List<SuppliedAsset> suppliedAssets, List<BorrowedAsset> borrowedAssets){
        this.healthFactor = healthFactor;
        this.totalCollateralBaseCF = totalCollateralBaseCF;
        this.totalCollateralBase = totalCollateralBase;
        this.totalDebtBase = totalDebtBase;
        this.suppliedAssets = suppliedAssets;
        this.borrowedAssets = borrowedAssets;
    }

    public double getHealthFactor() { return healthFactor; }
    public void setHealthFactor(double healthFactor) { this.healthFactor = healthFactor; }

    public double getTotalCollateralBaseCF() { return totalCollateralBaseCF; }
    public void setTotalCollateralBaseCF(double totalCollateralBaseCF) {
        this.totalCollateralBaseCF = totalCollateralBaseCF;
    }

    public double getTotalCollateralBase() { return totalCollateralBase; }
    public void setTotalCollateralBase(double totalCollateralBase) {
        this.totalCollateralBase = totalCollateralBase;
    }

    public double getTotalDebtBase() { return totalDebtBase; }
    public void setTotalDebtBase(double totalDebtBase) {
        this.totalDebtBase = totalDebtBase;
    }

    public List<SuppliedAsset> getSuppliedAssets() {return suppliedAssets;}
    public void setSuppliedAssets(List<SuppliedAsset> suppliedAssets) {this.suppliedAssets = suppliedAssets;}

    public List<BorrowedAsset> getBorrowedAssets() {return borrowedAssets;}
    public void setBorrowedAssets(List<BorrowedAsset> borrowedAssets) {this.borrowedAssets = borrowedAssets;}

    public String toString(){
        return "  Health Factor: "+(healthFactor > 10 ? "MAX" : String.format("%.2f", healthFactor))+
                "\n  Total Collateral: $"+String.format("%.2f", totalCollateralBase)+
                "\n  Total debt: $"+String.format("%.2f", totalDebtBase);
    }
}
