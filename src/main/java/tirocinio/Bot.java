package tirocinio;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.IOException;
import java.util.List;

public class Bot extends TelegramLongPollingBot {
    private final UserCollection userCollection;
    private final MyDataProcessor dataProcessor;

    public Bot(UserCollection usrCollection, MyDataProcessor dataProcessor){
        this.userCollection = usrCollection;
        this.dataProcessor = dataProcessor;
    }
    @Override
    public String getBotUsername() {
        return "tirocinioprojectdefi1_bot";
    }

    @Override
    public String getBotToken() {
        return "8428102252:AAEfYFL0FSwFw_pvtpXopxilDeB7jH1fO7g";
    }

    @Override
    public void onUpdateReceived(Update update){

        // Guardia: ignora aggiornamenti senza messaggio testuale
        if (update.getMessage() == null || update.getMessage().getText() == null) {
            return;
        }

        var msg = update.getMessage();
        var user = msg.getFrom();
        var id = user.getId();

        try {
            if(msg.getText().equals("/start")){
                startTheBot(id);
            }else if(msg.isCommand()){//se il messaggio ricevuto e' un comando
                manageCommands(msg.getText(), id);
            }else if(msg.getText().contains("-")){//se il messaggio ricevuto e' una parola d'ordine
                manageOrderPhrase(msg.getText(), id);
            }else {
                sendText(id, "'"+msg.getText()+"' is not a command!");
            }
        }catch (Exception e){
            // Log completo per debug, messaggio generico all'utente
            System.out.println("Error processing update from user: " + id + "\n" + e);
            sendText(id, "An unexpected error occurred. Please try again later.");
            // NON si rilancia — il thread rimane vivo
        }
    }

    private void startTheBot(Long id) throws IOException{
        if(userCollection.isRegistered(id)){
            sendText(id, "!!! You profile has already been created");
        }else {
            userCollection.saveNewUserById(id);
            sendText(id, "You profile has been created");

            System.out.println("New user registered! ID: " + id);
        }
        sendText(id, "If you want to add or modify your address use the command /updateaddress");
    }

    private void manageCommands(String command, Long id) throws Exception {
        if(userCollection.isRegistered(id)){
            switch (command){
                case "/updateaddress":
                    updateUserAddressCommand(id);
                    break;
                case "/showmyprofile":
                    showMyProfileCommand(id);
                    break;
                case "/updateriskappetite":
                    updateRiskAppetiteCommand(id);
                    break;
                case "/assistance":
                    getAssistanceCommand(id);
                    break;
                case "/enableaccount":
                    enableAccountCommand(id);
                    break;
                case "/disableaccount":
                    disableAccountCommand(id);
                    break;
                case "/deleteaccount":
                    deleteAccountCommand(id);
                    break;
                default:
                    sendText(id, "Invalid command!");
                    break;
            }
        }else{
            sendText(id, "!!! You don't have any account!" +
                    "\nIf you want to start a new account use /start");
        }
    }

    private void manageOrderPhrase(String text, Long id) throws Exception {
        if(userCollection.isRegistered(id)) {
            String orderPhrase = text.split("-")[0];
            switch(orderPhrase){
                case "address":
                    String address = text.split("-")[1];
                    updateUserAddress(id, address);
                    break;
                case "appetite":
                    String appetite = text.split("-")[1];
                    updateRiskAppetite(id, appetite);
                    break;
                default:
                    sendText(id, "Invalid order phrase!" +
                            "\n(If you are not trying to take any action avoid the character '-' while texting with this bot)!");
                    break;
            }
        }else{
            sendText(id, "Phrases with the character '-' are Order Phrases!"+
                    "\n!!! You don't have any account!" +
                    "\nIf you want to start a new account use /start");
        }
    }

    private void updateUserAddressCommand(Long id){
        String instructions = "Send your EVM public address (only for base L2) using this format:" +
                "\naddress-YourAddress" +
                "\nExample:" +
                "\naddress-0x1a5FdBc891c5D4E6aD68064Ae45D43146D4F9f3a";
        sendText(id, instructions);
    }

    private void updateUserAddress(Long id, String address) throws Exception {
        User user = userCollection.requireUserById(id);
        boolean success = user.setUserAddress(address);
        if(success){
            user.setEnabled(true);
            userCollection.saveChangesInDb();
            sendText(id, "Your address has been changed successfully!");
            ////////////////////////////////////////
            // Get market data
            List<Asset> userAssets = dataProcessor.getAllPositions(user.getUserAddress());
            UserMarketState userMarketState = dataProcessor.calculateUserMarketState(userAssets);
            user.setUserMarketState(userMarketState);
        }else {
            sendText(id, "Invalid address! Please use a valid EVM address!" +
                    "\nExample:" +
                    "\naddress-0x1a5FdBc891c5D4E6aD68064Ae45D43146D4F9f3a");
        }
    }

    private void updateRiskAppetiteCommand(Long id) {
        String instructions = "Choose your risk appetite (Aggressive, Moderate, Defensive):" +
                "\nappetite-YourRiskAppetite" +
                "\nExample:" +
                "\nappetite-aggressive";
        sendText(id, instructions);
    }

    private void updateRiskAppetite(Long id, String appetite) throws IOException{
        User user = userCollection.requireUserById(id);
        boolean updatedFlag = true;

        switch (appetite){
            case "aggressive":
                user.setRiskAppetite(Appetite.AGGRESSIVE);
                break;
            case "moderate":
                user.setRiskAppetite(Appetite.MODERATE);
                break;
            case "defensive":
                user.setRiskAppetite(Appetite.DEFENSIVE);
                break;
            default:
                sendText(id, "Invalid appetite! Please use a valid appetite!"+
                        "\nExample:" +
                        "\nappetite-aggressive");
                updatedFlag = false;
                break;
        }
        if(updatedFlag){
            userCollection.saveChangesInDb();
            sendText(id, "Risk appetite updated successfully!");
        }
    }

    private void showMyProfileCommand(Long id) throws Exception {
        User user = userCollection.requireUserById(id);

        if(user.getUserMarketState()==null && user.getUserAddress() != null && !user.getUserAddress().isEmpty()){
            sendText(user.getTelegramID(), "Fetching ...");
            List<Asset> userAssets = dataProcessor.getAllPositions(user.getUserAddress());
            UserMarketState userMarketState = dataProcessor.calculateUserMarketState(userAssets);
            user.setUserMarketState(userMarketState);
        }
        sendText(id, user.toString());
    }

    private void getAssistanceCommand(Long id)  throws IOException{
        User user = userCollection.requireUserById(id);
        if(!user.isEnabled()){
            sendText(id, "Please enable your account first! \n/enableaccount");
        }else{
            UserMarketState userMarketState = user.getUserMarketState();

            double amountToAdd = dataProcessor.findMinCollateralToAdd(
                    userMarketState.getTotalCollateralBaseCF(),
                    userMarketState.getTotalDebtBase(),
                    user.getRiskAppetite().getDesiredHealthFactor()+ 0.075
            );

            double amountToRepay = dataProcessor.findMinimumDebtToRepay(
                    userMarketState.getTotalCollateralBaseCF(),
                    userMarketState.getTotalDebtBase(),
                    user.getRiskAppetite().getDesiredHealthFactor()+ 0.075
            );

            sendText(id, "If you want to to fix your health factor:" +
                    "\nAdd $" + String.format("%.2f", amountToAdd)+ " of collateral"+
                    "\nOr" +
                    "\nRepay $" + String.format("%.2f", amountToRepay) + " of debt");
        }
    }

    private void enableAccountCommand(Long id) throws IOException{
        User user = userCollection.requireUserById(id);
        if(user.isEnabled()){
            sendText(id, "You profile has already been enabled!");
        }else if(user.getUserAddress()==null || user.getUserAddress().isEmpty()){
            sendText(id, "To enable your account you need an address!" +
                    "\nUse /updateaddress");
        }else{
            user.setEnabled(true);
            userCollection.saveChangesInDb();
            sendText(id, "You profile has been enabled!");
        }
    }

    private void disableAccountCommand(Long id) throws IOException{
        User user = userCollection.requireUserById(id);
        if(user.isEnabled()){
            user.setEnabled(false);
            userCollection.saveChangesInDb();
            sendText(id, "You profile has been disabled!");
        }else {
            sendText(id, "You profile has already been disabled!");
        }
    }

    private void deleteAccountCommand(Long id) throws IOException{
        User user = userCollection.requireUserById(id);
        if (user.isEnabled()) {
            sendText(id, "First disable your account.\nUse /disableaccount");
        } else {
            userCollection.deleteUserById(id);
            sendText(id, "All your data has been deleted.\nIf you want to start it all over from scratch use /start");
            System.out.println("Deleted the user with the ID: " + id);
        }
    }

    public void sendText(Long who, String what){
        SendMessage sm = SendMessage.builder()
                .chatId(who.toString()) //Who are we sending a message to
                .text(what).build();    //Message content
        try {
            execute(sm);                        //Actually sending the message
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}
