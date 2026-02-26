package tirocinio;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception  {
        DataBase db = new DataBase();
        UserCollection userCollection = new UserCollection(db);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        Bot bot = new Bot(userCollection);
        botsApi.registerBot(bot);

        MyDataProcessor dataProcessor = new MyDataProcessor();

        LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault());
        System.out.println("\n------------ Inizio del controllo: " + dateTime + " ------------");

        if(userCollection.getUsers().isEmpty()){
            System.out.println("No users in the database!");
        }else {
            for (User user : userCollection.getUsers()) {
                ///  ///////////////////////////////////////////////////////////////
                System.out.println("Scanning user with Id: "+user.getTelegramID());

                if(!user.isEnabled()) {
                    System.out.println("User: "+user.getTelegramID()+" is disabled!");
                }else{

                    List<Asset> userAssets =  dataProcessor.getAllPositions(user.getUserAddress());
                    UserMarketState userMarketState = dataProcessor.calculateUserMarketState(userAssets);
                    user.setUserMarketState(userMarketState);

                    double currentHealthFactor = userMarketState.getHealthFactor();
                    double desiredHealthFactor = user.getRiskAppetite().getDesiredHealthFactor();
                    //
                    if(currentHealthFactor <= desiredHealthFactor){
                        System.out.println("User: "+user.getTelegramID()+" is risking!");

                        bot.sendText(user.getTelegramID(), "LIQUIDATION ALERT !!!");
                        bot.sendText(user.getTelegramID(),"\nYour Health Factor has reached "+
                                currentHealthFactor+
                                "\nIf you want assistance to reduce the risk use /assistance");
                    }else{
                        System.out.println("User: "+user.getTelegramID()+" is safe!");
                    }
                }
                ///  ///////////////////////////////////////////////////////////////
            }
        }
        LocalDateTime dateTimeEnd = LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault());
        System.out.println("------------ Fine del controllo: " + dateTimeEnd+ " ------------");

    }
}