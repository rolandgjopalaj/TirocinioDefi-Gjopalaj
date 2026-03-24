package tirocinio;

import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.http.HttpService;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class MyDataProcessor {
    private final BlockChainDataFetcher dataFetcher;
    private final PriceFetcher priceFetcher;
    private final Web3j web3j;

    public MyDataProcessor() {
        web3j = Web3j.build(new HttpService("https://base-mainnet.g.alchemy.com/v2/LlsaIK9tp4QwUeqR8-oXY"));//https://base-mainnet.g.alchemy.com/v2/WO4Bw8tGDloyy5WLwOlRM
        dataFetcher = new BlockChainDataFetcher();
        priceFetcher = new PriceFetcher();
    }

    // Live mode - called by the bot
    public List<Asset> getAllPositions(String userAddress) throws Exception {
        return getAllPositions(userAddress, BlockChainDataFetcher.LATEST, 0);
    }

    // Backtesting mode - called by BacktestRunner
    public List<Asset> getAllPositions(String userAddress, DefaultBlockParameter blockParam, long blockNumber) throws Exception {
        // Step 1: Get entered markets
        List<String> assetsIn = dataFetcher.getUserAssetsIn(web3j, userAddress, blockParam);

        List<Asset> assetList = new ArrayList<>();

        for (String mToken : assetsIn) {

            BigInteger supplyBalance = dataFetcher.getBalanceOf(web3j, mToken, userAddress, blockParam);
            BigInteger borrowBalance = dataFetcher.getBorrowBalanceStored(web3j, mToken, userAddress, blockParam);

            if (supplyBalance.compareTo(BigInteger.ZERO) > 0 || borrowBalance.compareTo(BigInteger.ZERO) > 0) {

                String underlying = dataFetcher.getUnderlying(web3j, mToken, blockParam);
                BigInteger underlyingDecimals = dataFetcher.getUnderlyingDecimals(web3j, underlying, blockParam);
                String underlyingSymbol = dataFetcher.getUnderlyingSymbol(web3j, underlying, blockParam);

                double price;
                if(blockNumber == 0){//live mode
                    price = priceFetcher.getTokenPrice(underlying);
                }else{//historical price at a given block (time in the past)
                    price = priceFetcher.getTokenPriceAtBlock(underlying, blockNumber);
                }

                if (supplyBalance.compareTo(BigInteger.ZERO) > 0) {

                    BigInteger exchangeRate = dataFetcher.getExchangeRateStored(web3j, mToken, blockParam);
                    BigInteger supplyUnderlying = supplyBalance.multiply(exchangeRate).divide(BigInteger.TEN.pow(18));
                    double supply = Double.parseDouble(dataFetcher.formatAmount(supplyUnderlying, underlyingDecimals));

                    BigInteger collateralFactorRaw = dataFetcher.getCollateralFactorMantissa(web3j, mToken, blockParam);
                    double collateralFactor = Double.parseDouble(dataFetcher.formatAmount(collateralFactorRaw, BigInteger.valueOf(18)));

                    SuppliedAsset suppliedAsset = new SuppliedAsset(
                            underlyingSymbol,
                            underlying,
                            price,
                            supply,
                            collateralFactor
                    );
                    assetList.add(suppliedAsset);
                }
                if (borrowBalance.compareTo(BigInteger.ZERO) > 0) {
                    double borrow = Double.parseDouble(dataFetcher.formatAmount(borrowBalance, underlyingDecimals));

                    BorrowedAsset borrowedAsset = new BorrowedAsset(
                            underlyingSymbol,
                            underlying,
                            price,
                            borrow
                    );
                    assetList.add(borrowedAsset);
                }
            }
        }
        return assetList;
    }

    private double calculateTotalCollateralBaseWithCLT(List<SuppliedAsset>  suppliedAssets){
        double totalCollateralBase = 0.0;
        for(SuppliedAsset asset : suppliedAssets){
            double amountInUsd = asset.getBalance() * asset.getPrice();
            double totalWithCF = amountInUsd * asset.getCollateralFactor();
            totalCollateralBase += totalWithCF;
        }
        return totalCollateralBase;
    }

    private double calculateTotalCollateralBase(List<SuppliedAsset>  suppliedAssets){
        double totalCollateralBase = 0.0;
        for(SuppliedAsset asset : suppliedAssets){
            double amountInUsd = asset.getBalance() * asset.getPrice();
            totalCollateralBase += amountInUsd;
        }
        return totalCollateralBase;
    }

    private double calculateTotalBorrowsBase(List<BorrowedAsset> borrowedAssets){
        double totalBorrowsBase = 0.0;

        for(BorrowedAsset asset : borrowedAssets){
            double amountInUsd = asset.getDebt() * asset.getPrice();
            totalBorrowsBase += amountInUsd;
        }
        return  totalBorrowsBase;
    }

    private double calculateHealthFactor(double collateralBaseWithCtl, double debtBase){
        if (debtBase <= 0) {
            return Double.MAX_VALUE; // nessun debito = massima sicurezza
        }
        if (collateralBaseWithCtl < 0) {
            collateralBaseWithCtl = 0; // collaterale non può essere negativo
        }
        return collateralBaseWithCtl / debtBase;
    }

    public UserMarketState calculateUserMarketState(List<Asset> assets){
        List<SuppliedAsset> suppliedAssets = new ArrayList<>();
        List<BorrowedAsset> borrowedAssets = new ArrayList<>();

        for(Asset asset : assets){
            if(asset.getClass()==SuppliedAsset.class){
                suppliedAssets.add((SuppliedAsset) asset);
            }else {
                borrowedAssets.add((BorrowedAsset) asset);
            }
        }

        double totalCollateralBaseCF = calculateTotalCollateralBaseWithCLT(suppliedAssets);
        double totalCollateralBase = calculateTotalCollateralBase(suppliedAssets);
        double totalDebtBase = calculateTotalBorrowsBase(borrowedAssets);
        double healthFactor = calculateHealthFactor(totalCollateralBaseCF, totalDebtBase);

        return new UserMarketState(
                healthFactor,
                totalCollateralBaseCF,
                totalCollateralBase,
                totalDebtBase,
                suppliedAssets,
                borrowedAssets
        );
    }

    public double findMinCollateralToAdd(double collateralBaseWithCtl, double debtBase, double targetHF){
        // (CollateralCLT + AmountToAdd) / Debt = TargetHealthFactor
        if (debtBase <= 0) {
            return 0.0;
        }
        if (collateralBaseWithCtl < 0) {
            collateralBaseWithCtl = 0;
        }
        double needed = (targetHF * debtBase) - collateralBaseWithCtl;
        return Math.max(0.0, needed); // se negativo, HF già sopra target → 0
    }

    public double findMinimumDebtToRepay(double collateralBaseWithCtl, double debtBase, double targetHF){
        // CollateralCLT / (Debt - AmountToRepay) = TargetHealthFactor
        if (debtBase <= 0) {
            return 0.0;
        }
        if (targetHF <= 0) {
            return 0.0; // targetHF non valido
        }
        if (collateralBaseWithCtl < 0) {
            collateralBaseWithCtl = 0;
        }
        double needed = debtBase - (collateralBaseWithCtl / targetHF);
        return Math.max(0.0, needed); // se negativo, HF già sopra target → 0
    }

    public void shutdown() {
        web3j.shutdown();
    }
}
