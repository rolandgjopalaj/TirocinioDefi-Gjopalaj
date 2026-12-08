package tirocinio;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONObject;

import java.io.IOException;

public class PriceFetcher {

    private final OkHttpClient client;
    private final String urlStart;
    private final String urlEnd;
    private final String apiKey;


    public PriceFetcher(){
        client = new OkHttpClient();
        urlStart = "https://deep-index.moralis.io/api/v2.2/erc20/";
        urlEnd = "/price?chain=base";
        apiKey = Config.moralisApiKey();
    }

    public double getTokenPrice(String tokenAddress) throws IOException {
        String url = urlStart + tokenAddress + urlEnd;

        String stringResponse = sendRequest(url);
        JSONObject responseJson = new JSONObject(stringResponse);

        return responseJson.getDouble("usdPrice");
    }

    // Fetch token price at a given block (for backtesting)
    public double getTokenPriceAtBlock(String tokenAddress, long blockNumber) throws IOException {
        String url = urlStart + tokenAddress + urlEnd + "&to_block=" + blockNumber;

        String stringResponse = sendRequest(url);
        JSONObject responseJson = new JSONObject(stringResponse);

        return responseJson.getDouble("usdPrice");
    }

    private String sendRequest(String url) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .addHeader("X-API-Key", apiKey)
                .addHeader("accept", "application/json")
                .build();

        Response response = client.newCall(request).execute();

        assert response.body() != null;
        return response.body().string();
    }

}
