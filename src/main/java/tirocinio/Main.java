package tirocinio;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {

    public static void main(String[] args) throws Exception {

        DataBase db = new DataBase();
        UserCollection userCollection = new UserCollection(db);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        Bot telegramBot = new Bot(userCollection);
        botsApi.registerBot(telegramBot);

        Guardian guardian = new Guardian(userCollection, telegramBot);
        guardian.start();
    }
}