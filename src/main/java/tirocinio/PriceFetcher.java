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
        apiKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJub25jZSI6ImJjZWMzYzlhLWNkY2YtNGRlZS04ZjAxLWFmY2UxZTlkZjdlOCIsIm9yZ0lkIjoiMzgwMzUzIiwidXNlcklkIjoiMzkwODI5IiwidHlwZSI6IlBST0pFQ1QiLCJ0eXBlSWQiOiIzMmY0MjkzYy03NGQ2LTRhZDgtOGIwYi0yY2ZkNGJiMmExNjQiLCJpYXQiOjE3MDk2NTE2OTcsImV4cCI6NDg2NTQxMTY5N30.D0lQYbFCjlEJwBtnvC9WPcs3SO3LX2thVmVdk1gittg";
        //other api key = eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJub25jZSI6ImY3ZjJlNzgwLTFiNTItNDYzYy04ZjU2LTRmYWUyYmY5ZWY0ZiIsIm9yZ0lkIjoiNDg3OTQ5IiwidXNlcklkIjoiNTAyMDMyIiwidHlwZUlkIjoiZDE1NDg0YmYtYmUxZC00MGJlLWI4MDItN2M4ZDIxYTQzMjI0IiwidHlwZSI6IlBST0pFQ1QiLCJpYXQiOjE3NjcwMjA1MzUsImV4cCI6NDkyMjc4MDUzNX0.l8uiGANX9oLWa5_YawM58dahZp_ruUbNL3eGhX_10KM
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
