package tirocinio;

import org.web3j.protocol.core.DefaultBlockParameter;

import java.util.List;

public class BacktestRunner {

    // ─── Liquidation example from The Past ───────────────────────────────────
    private static final String   LIQUIDATED_USER   = "0x3253af552ddb4c494d10c1cb68ae6ee1b4133890";
    private static final long     LIQUIDATION_BLOCK = 18024910L;
    private static final Appetite USER_APPETITE     = Appetite.AGGRESSIVE;
    // ──────────────────────────────────────────────────────────────────────────

    // How many blocks before the liquidation to check (~30 min on Base)
    private static final long BLOCKS_BEFORE = 1000L;

    public void run() throws Exception {
        long checkBlock = LIQUIDATION_BLOCK - BLOCKS_BEFORE;

        System.out.println("==========================================");
        System.out.println("       BACKTEST - MOONWELL BASE           ");
        System.out.println("==========================================");
        System.out.println("User             : " + LIQUIDATED_USER);
        System.out.println("Liquidation block: " + LIQUIDATION_BLOCK);
        System.out.println("Check block      : " + checkBlock + " (~30 min before)");
        System.out.println("==========================================\n");

        MyDataProcessor processor = new MyDataProcessor();
        DefaultBlockParameter blockParam = BlockChainDataFetcher.atBlock(checkBlock);

        List<Asset> assets = processor.getAllPositions(LIQUIDATED_USER, blockParam, checkBlock);

        UserMarketState state = processor.calculateUserMarketState(assets);

        if (assets.isEmpty()) {
            System.out.println("No open positions found at block " + checkBlock);
            return;
        }

        // ─── Print market state ───────────────────────────────────────────────
        double hf = state.getHealthFactor();
        System.out.println("Health Factor at check block : " + String.format("%.4f", hf));
        System.out.println("Total Collateral             : $" + String.format("%.2f", state.getTotalCollateralBase()));
        System.out.println("Total Collateral (with CF)   : $" + String.format("%.2f", state.getTotalCollateralBaseCF()));
        System.out.println("Total Debt                   : $" + String.format("%.2f", state.getTotalDebtBase()));

        // ─── Supplied assets ─────────────────────────────────────────────────
        System.out.println("\nSupplied assets:");
        for (SuppliedAsset a : state.getSuppliedAssets()) {
            System.out.println("  " + a);
        }

        // ─── Borrowed assets ─────────────────────────────────────────────────
        System.out.println("\nBorrowed assets:");
        for (BorrowedAsset a : state.getBorrowedAssets()) {
            System.out.println("  " + a);
        }

        // ─── Bot alert simulation ─────────────────────────────────────────────
        System.out.println("\n--- Bot alert simulation ---");
        System.out.println("User appetite : " + USER_APPETITE.name());
        System.out.println("HF threshold  : " + USER_APPETITE.getDesiredHealthFactor());
        boolean wouldAlert = hf <= USER_APPETITE.getDesiredHealthFactor();
        System.out.println("Result        : " + (wouldAlert ? "ALERT WOULD HAVE BEEN SENT" : "No alert"));

        // ─── Assistance suggestions ───────────────────────────────────────────
        System.out.println("\n--- Assistance suggestions ---");
        double targetHF        = USER_APPETITE.getDesiredHealthFactor() + 0.075;
        double collateralToAdd = processor.findMinCollateralToAdd(state.getTotalCollateralBaseCF(), state.getTotalDebtBase(), targetHF);
        double debtToRepay     = processor.findMinimumDebtToRepay(state.getTotalCollateralBaseCF(), state.getTotalDebtBase(), targetHF);
        System.out.println("To reach HF " + String.format("%.3f", targetHF) + ":");
        System.out.println("  Add collateral : $" + String.format("%.2f", collateralToAdd));
        System.out.println("  Or repay debt  : $" + String.format("%.2f", debtToRepay));
    }

    public static void main(String[] args) throws Exception {

        new BacktestRunner().run();
    }
}