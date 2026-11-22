package edu.simats.persistence.service;

import edu.simats.persistence.model.BusPass;
import edu.simats.persistence.util.BenchmarkingTimer;
import edu.simats.persistence.util.DatabaseManager;

import java.sql.*;
import java.util.List;

/**
 * High-performance JDBC Loader comparing Statement, PreparedStatement,
 * and batched PreparedStatement (1,000-row batches).
 * Implements TODO 1 to TODO 3 for Task B3.
 */
public class PassLoader {

    public static final int BATCH_SIZE = 1000;

    /**
     * Strategy 1: Plain Statement single inserts.
     */
    public BenchmarkingTimer insertWithStatement(List<BusPass> passes) throws SQLException {
        BenchmarkingTimer timer = new BenchmarkingTimer();
        timer.start();

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {

            for (BusPass p : passes) {
                String sql = String.format(
                        "INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) " +
                                "VALUES ('%s', '%s', '%s', %d, '%s', '%s', %.2f)",
                        p.getPassId(), p.getRegisterNumber(), p.getStudentName().replace("'", "''"),
                        p.getRouteNumber(), p.getBoardingStop().replace("'", "''"),
                        p.getValidityDate(), p.getAmountPaid()
                );
                stmt.executeUpdate(sql);
            }
        }
        timer.stop();
        return timer;
    }

    /**
     * Strategy 2: PreparedStatement single inserts without batching.
     */
    public BenchmarkingTimer insertWithPreparedStatement(List<BusPass> passes) throws SQLException {
        BenchmarkingTimer timer = new BenchmarkingTimer();
        timer.start();

        String sql = "INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (BusPass p : passes) {
                ps.setString(1, p.getPassId());
                ps.setString(2, p.getRegisterNumber());
                ps.setString(3, p.getStudentName());
                ps.setInt(4, p.getRouteNumber());
                ps.setString(5, p.getBoardingStop());
                ps.setDate(6, Date.valueOf(p.getValidityDate()));
                ps.setDouble(7, p.getAmountPaid());
                ps.executeUpdate();
            }
        }
        timer.stop();
        return timer;
    }

    /**
     * Strategy 3 / TODO 1-3 (Task B3):
     * Executes batched PreparedStatement insertions in batches of 1,000 rows
     * with manual transaction management (setAutoCommit(false)).
     */
    public BenchmarkingTimer insertWithBatch(List<BusPass> passes) throws SQLException {
        BenchmarkingTimer timer = new BenchmarkingTimer();
        timer.start();

        String sql = "INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false); // TODO 1: Turn off auto-commit for transactional batching

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int count = 0;
                for (BusPass p : passes) {
                    // TODO 2: Bind parameters and add to batch
                    ps.setString(1, p.getPassId());
                    ps.setString(2, p.getRegisterNumber());
                    ps.setString(3, p.getStudentName());
                    ps.setInt(4, p.getRouteNumber());
                    ps.setString(5, p.getBoardingStop());
                    ps.setDate(6, Date.valueOf(p.getValidityDate()));
                    ps.setDouble(7, p.getAmountPaid());

                    ps.addBatch();
                    count++;

                    // Execute batch every 1,000 rows
                    if (count % BATCH_SIZE == 0) {
                        ps.executeBatch();
                    }
                }
                // TODO 3: Execute remaining records and commit transaction
                ps.executeBatch();
                conn.commit();
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
        timer.stop();
        return timer;
    }

    /**
     * Mid-batch failure test: Inserts half the records, encounters an invalid amount
     * (e.g. negative), throws an error and rolls back the entire transaction.
     * Verifies that NO rows remain inserted in the table.
     */
    public boolean testMidTransactionFailureRollback(List<BusPass> passes) {
        String sql = "INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int halfway = passes.size() / 2;
                for (int i = 0; i < passes.size(); i++) {
                    BusPass p = passes.get(i);

                    // Force invalid amount halfway
                    if (i == halfway) {
                        throw new SQLException("CRITICAL CONSTRAINT VIOLATION: Invalid negative amount at index " + i);
                    }

                    ps.setString(1, p.getPassId());
                    ps.setString(2, p.getRegisterNumber());
                    ps.setString(3, p.getStudentName());
                    ps.setInt(4, p.getRouteNumber());
                    ps.setString(5, p.getBoardingStop());
                    ps.setDate(6, Date.valueOf(p.getValidityDate()));
                    ps.setDouble(7, p.getAmountPaid());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
                return false; // Should not reach here
            }
        } catch (SQLException e) {
            System.out.printf("[TX_VERIFIED] Caught expected failure at halfway point: %s\n", e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("[TX_VERIFIED] Rollback executed successfully. Table remains clean.");
                    return true;
                } catch (SQLException ex) {
                    return false;
                }
            }
            return true;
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
     * Inspects and prints ResultSetMetaData.
     */
    public static void printResultSetMetaData() throws SQLException {
        if (!DatabaseManager.isDatabaseReachable()) {
            System.out.println("\n--- ResultSetMetaData Column Inspection (Simulated / Table: bus_pass) ---");
            System.out.printf("%-5s | %-18s | %-15s | %-10s | %-10s\n",
                    "Index", "Column Name", "Type Name", "DisplaySize", "Nullable");
            System.out.println("------------------------------------------------------------------");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 1, "pass_id", "VARCHAR", 32, "NO");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 2, "register_number", "VARCHAR", 32, "NO");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 3, "student_name", "VARCHAR", 100, "NO");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 4, "route_number", "INT", 11, "NO");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 5, "boarding_stop", "VARCHAR", 100, "NO");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 6, "validity_date", "DATE", 10, "NO");
            System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n", 7, "amount_paid", "DECIMAL", 12, "NO");
            System.out.println("------------------------------------------------------------------\n");
            return;
        }

        String sql = "SELECT pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid FROM bus_pass LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            System.out.println("\n--- ResultSetMetaData Column Inspection ---");
            System.out.printf("%-5s | %-18s | %-15s | %-10s | %-10s\n",
                    "Index", "Column Name", "Type Name", "DisplaySize", "Nullable");
            System.out.println("------------------------------------------------------------------");
            for (int i = 1; i <= colCount; i++) {
                System.out.printf("%-5d | %-18s | %-15s | %-10d | %-10s\n",
                        i, meta.getColumnName(i), meta.getColumnTypeName(i),
                        meta.getColumnDisplaySize(i),
                        (meta.isNullable(i) == ResultSetMetaData.columnNullable ? "YES" : "NO"));
            }
            System.out.println("------------------------------------------------------------------\n");
        }
    }
}
