package tirocinio;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class User {
    private String userAddress; //"0x79f4872c47ced153f5f40ba26f71fa34be5099aa"
    private Long telegramID;
    private boolean enabled;
    private Appetite riskAppetite;

    @JsonIgnore
    private UserMarketState userMarketState;

    public User() {
        this.userAddress = "";
        enabled = false;
        riskAppetite = Appetite.MODERATE;
        userAddress = null;
    }

    public User(Long telegramID) {
        this.telegramID = telegramID;
        this.userAddress = "";
        enabled = false;
        riskAppetite = Appetite.MODERATE;
        userAddress = null;
    }

    public User(Long telegramID, String userAddress) {
        this.telegramID = telegramID;
        this.userAddress = userAddress;
        enabled = false;
        riskAppetite = Appetite.MODERATE;
        userAddress = null;
    }

    public String getUserAddress() {return userAddress;}

    public boolean setUserAddress(String userAddress) {
        boolean result = isValidEvmAddress(userAddress);
        if(result){
            this.userAddress = userAddress;
            return true;
        }else{
            return false;
        }
    }

    public Long getTelegramID() {return telegramID;}

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Appetite getRiskAppetite() { return riskAppetite; }
    public void setRiskAppetite(Appetite appetite) { this.riskAppetite = appetite; }

    public UserMarketState getUserMarketState() {return userMarketState;}
    public void setUserMarketState(UserMarketState userMarketState) {this.userMarketState = userMarketState;}

    private boolean isValidEvmAddress(String address) {
        String regex = "^(0x)?[0-9a-fA-F]{40}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(address);
        return matcher.matches();
    }

    public String toString(){
        StringBuilder output = new StringBuilder("ID: " + this.telegramID.toString());

        if(this.enabled){
            output.append("\nAccount ENABLED");
        }else {
            output.append("\nAccount DISABLED");
        }

        output.append("\nRisk Appetite: " + this.riskAppetite.toString());

        output.append("\n\nADDRESS: " + this.userAddress);

        if(this.userMarketState != null) {
            output.append("\n\n").append("User Market State:\n").append(this.userMarketState.toString());
        }

        return output.toString();
    }
}
