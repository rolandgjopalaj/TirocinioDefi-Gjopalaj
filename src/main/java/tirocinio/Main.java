package tirocinio;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception  {
        DataBase db = new DataBase();
        UserCollection userCollection = new UserCollection(db);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        Bot bot = new Bot(userCollection);
        botsApi.registerBot(bot);


        /// Provare la classe BlockChainDataFetcher
        String userAddress = "0x79f4872c47ced153f5f40ba26f71fa34be5099aa";
        BlockChainDataFetcher dataFetcher = new BlockChainDataFetcher();
        Web3j web3j = Web3j.build(new HttpService("https://base-mainnet.g.alchemy.com/v2/WO4Bw8tGDloyy5WLwOlRM"));
        PriceFetcher priceFetcher = new PriceFetcher();

        List<String> assetsIn = dataFetcher.getUserAssetsIn(web3j, userAddress);

        List<Asset> assetList = new ArrayList<>();

        for (String mToken : assetsIn) {

            BigInteger supplyBalance = dataFetcher.getBalanceOf(web3j, mToken, userAddress);
            BigInteger borrowBalance = dataFetcher.getBorrowBalanceStored(web3j, mToken, userAddress);

            if (supplyBalance.compareTo(BigInteger.ZERO) > 0 || borrowBalance.compareTo(BigInteger.ZERO) > 0) {

                String underlying = dataFetcher.getUnderlying(web3j, mToken);
                BigInteger underlyingDecimals = dataFetcher.getUnderlyingDecimals(web3j, underlying);
                String underlyingSymbol = dataFetcher.getUnderlyingSymbol(web3j, underlying);
                double price = priceFetcher.getTokenPrice(underlying);

                if (supplyBalance.compareTo(BigInteger.ZERO) > 0) {

                    BigInteger exchangeRate = dataFetcher.getExchangeRateStored(web3j, mToken);
                    BigInteger supplyUnderlying = supplyBalance.multiply(exchangeRate).divide(BigInteger.TEN.pow(18));
                    double supply = Double.parseDouble(dataFetcher.formatAmount(supplyUnderlying, underlyingDecimals));

                    BigInteger collateralFactorRaw = dataFetcher.getCollateralFactorMantissa(web3j, mToken);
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
        web3j.shutdown();

        for(Asset asset : assetList){
            System.out.println(asset.toString());
        }

    }
}