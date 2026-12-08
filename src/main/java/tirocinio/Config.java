package tirocinio;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.ArrayList;
import java.util.List;

public final class Config {

    private static String telegramBotToken;
    private static String moralisApiKey;
    private static String alchemyApiKey;

    private Config(){

    }

    public static void load(){
        // Da chiamare come prima cosa nel main. Esce se manca qualche variabile
        Dotenv env = Dotenv.configure().ignoreIfMissing().load();
        List<String> missing = new ArrayList<>();

        telegramBotToken = read(env, "TELEGRAM_BOT_TOKEN", missing);
        moralisApiKey    = read(env, "MORALIS_API_KEY", missing);
        alchemyApiKey    = read(env, "ALCHEMY_API_KEY", missing);

        if (!missing.isEmpty()) {
            System.err.println("Configurazione mancante: " + String.join(", ", missing));
            System.err.println("Copia .env.example in .env e compila i valori.");
            System.exit(1);
        }
    }

    private static String read(Dotenv env, String name, List<String> missing) {
        String v = env.get(name);
        if (v == null || v.isBlank()) { missing.add(name); return null; }
        return v.trim();
    }

    public static String telegramBotToken() { return telegramBotToken; }
    public static String moralisApiKey()    { return moralisApiKey; }
    public static String alchemyRpcUrl()    { return "https://base-mainnet.g.alchemy.com/v2/" + alchemyApiKey; }

}
