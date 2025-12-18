package tirocinio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class User {
    private String userAddress; //"0x79f4872c47ced153f5f40ba26f71fa34be5099aa"
    private Long telegramID;
    private boolean enabled;


    public User() {
        this.userAddress = "";
        enabled = false;
    }

    public User(Long telegramID) {
        this.telegramID = telegramID;
        this.userAddress = "";
        this.enabled = false;
    }

    public User(Long telegramID, String userAddress) {
        this.telegramID = telegramID;
        this.userAddress = userAddress;
        this.enabled = false;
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

    public String toString(){
        return "Id: "+this.telegramID+
                "\nAccount enabled: "+this.enabled +
                "\nAddress: "+this.userAddress;
    }

    private boolean isValidEvmAddress(String address) {
        String regex = "^(0x)?[0-9a-fA-F]{40}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(address);
        return matcher.matches();
    }
}
