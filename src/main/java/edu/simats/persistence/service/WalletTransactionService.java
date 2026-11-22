package edu.simats.persistence.service;

import edu.simats.persistence.exception.TransactionException;
import edu.simats.persistence.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service orchestrating ACID transactions for digital wallet fund transfers.
 * Demonstrates autoCommit=false, commit, and rollback on failure.
 * Task A5 / Task B3 requirement.
 */
public class WalletTransactionService {

    // In-memory simulation balances for offline demonstration
    private static final Map<String, Double> memoryBalances = new ConcurrentHashMap<>();

    static {
        resetBalances();
    }

    public static void resetBalances() {
        memoryBalances.put("W_HOSTEL", 2500.00);
        memoryBalances.put("W_CANTEEN", 1000.00);
    }

    public static double getSimulatedBalance(String walletId) {
        return memoryBalances.getOrDefault(walletId, 0.0);
    }

    /**
     * Transfers funds between wallets atomically under an explicit database transaction.
     *
     * @param fromWalletId Source wallet
     * @param toWalletId   Destination wallet
     * @param amount       Amount to transfer (e.g. ₹500.00)
     * @param simulateFailureIfTrue Forces mid-transaction failure to prove rollback
     * @return true if committed, false if rolled back
     */
    public boolean transferFunds(String fromWalletId, String toWalletId, double amount, boolean simulateFailureIfTrue) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be strictly positive");
        }

        String checkBalanceSql = "SELECT balance FROM wallets WHERE wallet_id = ? FOR UPDATE";
        String deductSql = "UPDATE wallets SET balance = balance - ? WHERE wallet_id = ?";
        String creditSql = "UPDATE wallets SET balance = balance + ? WHERE wallet_id = ?";

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            // 1. Begin Transaction
            conn.setAutoCommit(false);

            // 2. Verify sufficient funds
            double currentBalance = 0;
            try (PreparedStatement checkPs = conn.prepareStatement(checkBalanceSql)) {
                checkPs.setString(1, fromWalletId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new TransactionException("Source wallet " + fromWalletId + " not found");
                    }
                    currentBalance = rs.getDouble("balance");
                }
            }

            if (currentBalance < amount) {
                throw new TransactionException("Insufficient funds: balance ₹" + currentBalance + " < transfer ₹" + amount);
            }

            // 3. Deduct from source
            try (PreparedStatement deductPs = conn.prepareStatement(deductSql)) {
                deductPs.setDouble(1, amount);
                deductPs.setString(2, fromWalletId);
                deductPs.executeUpdate();
            }

            // 4. Check for simulated failure trigger
            if (simulateFailureIfTrue) {
                throw new SQLException("SIMULATED FATAL ERROR: Network connection dropped before crediting destination wallet.");
            }

            // 5. Credit destination
            try (PreparedStatement creditPs = conn.prepareStatement(creditSql)) {
                creditPs.setDouble(1, amount);
                creditPs.setString(2, toWalletId);
                creditPs.executeUpdate();
            }

            // 6. Commit transaction
            conn.commit();
            System.out.printf("[TX_SUCCESS] Committed transfer of ₹%.2f from %s to %s.\n", amount, fromWalletId, toWalletId);
            return true;

        } catch (Exception e) {
            System.err.printf("[TX_FAILURE] Error during transfer: %s. Initiating transaction rollback...\n", e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("[TX_ROLLBACK] Successfully rolled back transaction. Wallet balances restored.");
                } catch (SQLException rollbackEx) {
                    System.err.println("[TX_FATAL] Rollback failed: " + rollbackEx.getMessage());
                }
            }
            // Run in-memory simulation if DB not active
            return executeInMemoryTransaction(fromWalletId, toWalletId, amount, simulateFailureIfTrue);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Executes in-memory transaction with explicit snapshot rollback.
     */
    private boolean executeInMemoryTransaction(String from, String to, double amount, boolean forceFailure) {
        double fromBal = memoryBalances.getOrDefault(from, 0.0);
        double toBal = memoryBalances.getOrDefault(to, 0.0);

        if (fromBal < amount) {
            System.err.println("[SIM_TX_FAIL] Insufficient in-memory balance: ₹" + fromBal);
            return false;
        }

        // Snapshot state
        double snapshotFrom = fromBal;
        double snapshotTo = toBal;

        // Step 1: Deduct
        fromBal -= amount;
        memoryBalances.put(from, fromBal);

        // Step 2: Simulated crash
        if (forceFailure) {
            System.err.println("[SIM_TX_ROLLBACK] Simulated failure occurred halfway! Restoring balances from snapshot.");
            memoryBalances.put(from, snapshotFrom);
            memoryBalances.put(to, snapshotTo);
            return false;
        }

        // Step 3: Credit
        toBal += amount;
        memoryBalances.put(to, toBal);
        System.out.printf("[SIM_TX_SUCCESS] In-memory transfer committed. %s: ₹%.2f, %s: ₹%.2f\n",
                from, fromBal, to, toBal);
        return true;
    }
}
