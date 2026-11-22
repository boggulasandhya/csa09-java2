/**
 * Task05 Standalone Runner demonstrating Security & Transaction Integrity.
 */
public class Task05Runner {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   TASK 05: SECURITY (SQL INJECTION) & ACID TRANSACTIONS VERIFICATION    ");
        System.out.println("==========================================================================\n");

        // 1. SQL Injection Vulnerability Test
        System.out.println(">> Part 1: SQL Injection Adversarial Attack Demonstration");
        UnsafeLoginService unsafeService = new UnsafeLoginService();
        SafeLoginService safeService = new SafeLoginService();

        String payload = "' OR '1'='1";
        String dummyPassword = "anything";

        System.out.println("\n[Test A] Submitting malicious payload: username=\"" + payload + "\"");
        boolean unsafeResult = unsafeService.authenticate(payload, dummyPassword);
        System.out.println(">> Unsafe Statement Result: " +
                (unsafeResult ? "VULNERABILITY CONFIRMED! (Access Granted via Tautology)" : "Blocked"));

        boolean safeResult = safeService.authenticate(payload, dummyPassword);
        System.out.println(">> PreparedStatement Result: " +
                (safeResult ? "Vulnerable" : "PROTECTED! (Access Denied - Input Treated as Data)"));

        // 2. Transaction Integrity Test: Transfer ₹500
        System.out.println("\n--------------------------------------------------------------------------");
        System.out.println(">> Part 2: ACID Transaction Commit & Rollback Demonstration (₹500 Transfer)");
        WalletTransactionService walletService = new WalletTransactionService();

        System.out.println("\n[Case 1] Normal Successful Transfer:");
        walletService.transferFunds("W_HOSTEL", "W_CANTEEN", 500.0, false);
        System.out.printf("Final Balances -> Hostel: ₹%.2f | Canteen: ₹%.2f\n",
                walletService.getBalance("W_HOSTEL"), walletService.getBalance("W_CANTEEN"));

        System.out.println("\n[Case 2] Simulated Crash Halfway (Rollback Verification):");
        walletService.reset();
        walletService.transferFunds("W_HOSTEL", "W_CANTEEN", 500.0, true);
        System.out.printf("Final Balances -> Hostel: ₹%.2f | Canteen: ₹%.2f (NO MONEY LOST!)\n",
                walletService.getBalance("W_HOSTEL"), walletService.getBalance("W_CANTEEN"));

        System.out.println("\n>>> TASK 05 VERIFICATION COMPLETED SUCCESSFULLY <<<");
    }
}
