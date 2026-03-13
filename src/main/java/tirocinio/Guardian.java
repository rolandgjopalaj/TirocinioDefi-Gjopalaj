package tirocinio;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Guardian {
    // Un solo thread che esegue periodicamente il task
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final UserCollection userCollection;
    private final MyDataProcessor dataProcessor;
    private final Bot telegramBot;

    public Guardian(UserCollection userCollection, Bot telegramBot, MyDataProcessor dataProcessor) {
        this.userCollection = userCollection;
        this.telegramBot = telegramBot;
        this.dataProcessor = dataProcessor;
    }

    public void start(){
        Runnable task = () -> {
            try {
                run();
            } catch (Exception e) {
                System.out.println("Error during Guardian cycle: " + e);
            }
        };
        long initialDelay = 0L; // delay iniziale
        long period = 30L;      // ogni 10 minuti/seconds
        scheduler.scheduleAtFixedRate(task, initialDelay, period, TimeUnit.SECONDS);
    }

    // Chiamalo quando vuoi fermare l'applicazione
    public void stop() {
        scheduler.shutdown();
    }

    // Run the guardian
    private void run() throws Exception {
        LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault());
        System.out.println("\n------------ Inizio del controllo: " + dateTime + " ------------");

        if(userCollection.getUsers().isEmpty()){
            System.out.println("No users in the database!");
        }else {
            for (User user : userCollection.getUsers()) {
                performUserControl(user);
            }
        }
        LocalDateTime dateTimeEnd = LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault());
        System.out.println("------------ Fine del controllo: " + dateTimeEnd+ " ------------");
    }

    private void performUserControl(User user) throws Exception {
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

                telegramBot.sendText(user.getTelegramID(), "LIQUIDATION ALERT !!!");
                telegramBot.sendText(user.getTelegramID(),"\nYour Health Factor has reached "+
                        currentHealthFactor+
                        "\nIf you want assistance to reduce the risk use /assistance");
            }else{
                System.out.println("User: "+user.getTelegramID()+" is safe!");
            }
        }
    }
}
