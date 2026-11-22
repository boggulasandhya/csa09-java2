import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Task A5 / Task B3: Wallet Transaction Service.
 * Transfers ₹500 from Hostel Wallet to Canteen Wallet with atomic commit and rollback.
 */
public class WalletTransactionService {

    private final Map<String, Double> balances = new ConcurrentHashMap<>();

    public WalletTransactionService() {
        reset();
    }

    public void reset() {
        balances.put("W_HOSTEL", 2500.00);
        balances.put("W_CANTEEN", 1000.00);
    }

    public double getBalance(String id) {
        return balances.getOrDefault(id, 0.0);
    }

    /**
     * Executes atomic wallet transfer.
     * If forceCrash is true, simulates network/system crash after debit, triggering rollback.
     */
    public boolean transferFunds(String from, String to, double amount, boolean forceCrash) {
        System.out.printf("Initiating Transfer: ₹%.2f from %s (Balance: ₹%.2f) to %s (Balance: ₹%.2f)\n",
                amount, from, balances.get(from), to, balances.get(to));

        // Snapshot initial state (simulating DB transaction start)
        double initialFrom = balances.get(from);
        double initialTo = balances.get(to);

        if (initialFrom < amount) {
            System.err.println("[TX_ERROR] Insufficient balance for transfer.");
            return false;
        }

        try {
            // Step 1: Debit from source
            balances.put(from, initialFrom - amount);
            System.out.printf("  [Step 1] Debited ₹%.2f from %s. New source balance: ₹%.2f\n",
                    amount, from, balances.get(from));

            // Step 2: Simulated failure trigger
            if (forceCrash) {
                throw new RuntimeException("NETWORK FAULT: Connection lost before credit could be processed!");
            }

            // Step 3: Credit to destination
            balances.put(to, initialTo + amount);
            System.out.printf("  [Step 2] Credited ₹%.2f to %s. New destination balance: ₹%.2f\n",
                    amount, to, balances.get(to));

            System.out.println("  [TX_COMMIT] Transaction successfully committed. All updates finalized.");
            return true;

        } catch (Exception ex) {
            System.err.println("  [TX_EXCEPTION] " + ex.getMessage());
            // Rollback: restore initial snapshot
            balances.put(from, initialFrom);
            balances.put(to, initialTo);
            System.err.println("  [TX_ROLLBACK] Rollback executed! Funds restored to initial state.");
            return false;
        }
    }
}
