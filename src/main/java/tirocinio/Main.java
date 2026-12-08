package tirocinio;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {

    public static void main(String[] args) throws Exception {

        Config.load();

        DataBase db = new DataBase();
        UserCollection userCollection = new UserCollection(db);
        MyDataProcessor dataProcessor = new MyDataProcessor();

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        Bot telegramBot = new Bot(userCollection, dataProcessor);
        botsApi.registerBot(telegramBot);

        Guardian guardian = new Guardian(userCollection, telegramBot, dataProcessor);
        guardian.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            guardian.stop();
            dataProcessor.shutdown();
        }));

    }
}