package tirocinio;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception  {
        DataBase db = new DataBase();
        UserCollection userCollection = new UserCollection(db);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        Bot bot = new Bot(userCollection);
        botsApi.registerBot(bot);
        MyDataProcessor dataProcessor = new MyDataProcessor();

        /// Provare la classe MyDataProcessor
        String userAddress = "0x79f4872c47ced153f5f40ba26f71fa34be5099aa";
        List<Asset> userAssets =  dataProcessor.getAllPositions(userAddress);
        UserMarketState userMarketState = dataProcessor.calculateUserMarketState(userAssets);

        for(Asset asset : userAssets){
            System.out.println(asset.toString());
        }

        System.out.println("Health Factor: "+userMarketState.getHealthFactor());
        System.out.println("Total collateral: $"+userMarketState.getTotalCollateralBase());
        System.out.println("Total debt: $"+userMarketState.getTotalDebtBase());

    }
}