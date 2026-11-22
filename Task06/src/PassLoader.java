import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Task B3: JDBC Performance Comparison & Batch Processing.
 * Completes TODO 1 to TODO 3:
 * - TODO 1: Turn off auto-commit
 * - TODO 2: Bind parameters and add to batch
 * - TODO 3: Execute batches of 1,000 rows and commit transaction
 */
public class PassLoader {

    public static final int BATCH_SIZE = 1000;

    /**
     * Completes TODO 1-3: Transactional Batch Inserts in chunks of 1,000 rows.
     */
    public long insertBatched(Connection conn, List<String[]> records) throws SQLException {
        String sql = "INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        long startTime = System.currentTimeMillis();

        // TODO 1: Set autoCommit to false for transactional batching
        conn.setAutoCommit(false);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int count = 0;
            for (String[] r : records) {
                // TODO 2: Bind parameters and add to batch
                ps.setString(1, r[0]);
                ps.setString(2, r[1]);
                ps.setString(3, r[2]);
                ps.setInt(4, Integer.parseInt(r[3]));
                ps.setString(5, r[4]);
                ps.setDate(6, Date.valueOf(r[5]));
                ps.setDouble(7, Double.parseDouble(r[6]));
                ps.addBatch();
                count++;

                // Execute batch every 1,000 rows
                if (count % BATCH_SIZE == 0) {
                    ps.executeBatch();
                }
            }
            // TODO 3: Execute any remaining records and commit
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

        return System.currentTimeMillis() - startTime;
    }

    /**
     * Inspects column metadata using ResultSetMetaData.
     */
    public static void displayResultSetMetaData(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();
        System.out.println("\n--- ResultSetMetaData Column Types & Properties ---");
        for (int i = 1; i <= cols; i++) {
            System.out.printf("  Column %d: %-18s | Type: %-12s | Nullable: %s\n",
                    i, meta.getColumnName(i), meta.getColumnTypeName(i),
                    meta.isNullable(i) == ResultSetMetaData.columnNullable ? "YES" : "NO");
        }
    }
}
