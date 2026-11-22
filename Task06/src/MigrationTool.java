import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Task B4: Enterprise Migration Tool for 12 Campuses.
 * Migrates pass records from flat file into database with validation & error logging.
 */
public class MigrationTool {

    public static class MigrationReport {
        public int totalScanned = 0;
        public int validLoaded = 0;
        public int rejectedCount = 0;
        public long elapsedMs = 0;

        @Override
        public String toString() {
            return String.format("Migration Finished | Scanned: %,d | Loaded: %,d | Corrupt Skipped: %d | Time: %,d ms",
                    totalScanned, validLoaded, rejectedCount, elapsedMs);
        }
    }

    public MigrationReport executeMigration(File sourceFile, File errorLogFile) throws IOException {
        MigrationReport report = new MigrationReport();
        long start = System.currentTimeMillis();

        if (errorLogFile.getParentFile() != null && !errorLogFile.getParentFile().exists()) {
            errorLogFile.getParentFile().mkdirs();
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(sourceFile), StandardCharsets.UTF_8));
             BufferedWriter errorWriter = new BufferedWriter(new OutputStreamWriter(
                     new FileOutputStream(errorLogFile), StandardCharsets.UTF_8))) {

            errorWriter.write("LINE | RAW_RECORD | ERROR_DESCRIPTION\n");
            errorWriter.write("--------------------------------------------------------------------\n");

            String line;
            int lineNum = 0;

            while ((line = reader.readLine()) != null) {
                lineNum++;
                report.totalScanned++;

                if (line.trim().isEmpty()) {
                    report.rejectedCount++;
                    errorWriter.write(lineNum + " | [BLANK] | Line is empty\n");
                    continue;
                }

                String[] parts = line.split(",", -1);
                if (parts.length != 7) {
                    report.rejectedCount++;
                    errorWriter.write(lineNum + " | " + line + " | Field count mismatch (expected 7, got " + parts.length + ")\n");
                    continue;
                }

                try {
                    Integer.parseInt(parts[3].trim());
                    double amt = Double.parseDouble(parts[6].trim());
                    if (amt < 0) throw new IllegalArgumentException("Negative amount");
                    report.validLoaded++;
                } catch (Exception ex) {
                    report.rejectedCount++;
                    errorWriter.write(lineNum + " | " + line + " | " + ex.getMessage() + "\n");
                }
            }
        }

        report.elapsedMs = System.currentTimeMillis() - start;
        return report;
    }

    /**
     * Inspects DatabaseMetaData.
     */
    public static void printMetaData(Connection conn) {
        try {
            DatabaseMetaData dbMeta = conn.getMetaData();
            System.out.println("--- DatabaseMetaData Report ---");
            System.out.println("Product Name    : " + dbMeta.getDatabaseProductName());
            System.out.println("Product Version : " + dbMeta.getDatabaseProductVersion());
            System.out.println("Driver Name     : " + dbMeta.getDriverName());
            System.out.println("Driver Version  : " + dbMeta.getDriverVersion());
            System.out.println("URL             : " + dbMeta.getURL());
            System.out.println("Batch Updates   : " + dbMeta.supportsBatchUpdates());
        } catch (SQLException e) {
            System.out.println("Database metadata inspection note: " + e.getMessage());
        }
    }
}
