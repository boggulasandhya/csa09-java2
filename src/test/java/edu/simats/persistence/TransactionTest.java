package edu.simats.persistence;

import edu.simats.persistence.service.WalletTransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionTest {

    private WalletTransactionService walletService;

    @BeforeEach
    public void setup() {
        walletService = new WalletTransactionService();
        WalletTransactionService.resetBalances();
    }

    @Test
    public void testSuccessfulTransferCommitsAtomically() {
        boolean success = walletService.transferFunds("W_HOSTEL", "W_CANTEEN", 500.0, false);
        assertTrue(success);
        assertEquals(2000.0, WalletTransactionService.getSimulatedBalance("W_HOSTEL"));
        assertEquals(1500.0, WalletTransactionService.getSimulatedBalance("W_CANTEEN"));
    }

    @Test
    public void testFailedTransferTriggersAtomicRollback() {
        boolean success = walletService.transferFunds("W_HOSTEL", "W_CANTEEN", 500.0, true);
        assertFalse(success, "Simulated crash should return false (rollback)");
        // Balances must be perfectly preserved
        assertEquals(2500.0, WalletTransactionService.getSimulatedBalance("W_HOSTEL"));
        assertEquals(1000.0, WalletTransactionService.getSimulatedBalance("W_CANTEEN"));
    }
}
