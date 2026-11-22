import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Task A1 / Task B1: Resilient Delimited File Store.
 * Completes TODO 1: reads line by line, skips damaged lines, returns matching record.
 */
public class PassStore {

    private final File dataFile;

    public PassStore(File dataFile) {
        this.dataFile = dataFile;
    }

    public synchronized void add(BusPass pass) throws IOException {
        File parent = dataFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(dataFile, true), StandardCharsets.UTF_8))) {
            writer.write(pass.toDelimitedString());
            writer.newLine();
            writer.flush();
        }
    }

    /**
     * Complete TODO 1 in PassStore.find():
     * read line by line, skip damaged lines and return the matching record.
     * Expected output: P1003 record, followed by null for the damaged P1002 line.
     */
    public BusPass find(String passId) throws IOException {
        if (passId == null || passId.trim().isEmpty() || !dataFile.exists()) {
            return null;
        }

        String searchId = passId.trim();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",", -1);
                if (parts.length < 1) continue;

                String currentId = parts[0].trim();
                if (currentId.equalsIgnoreCase(searchId)) {
                    try {
                        return BusPass.fromDelimitedString(line);
                    } catch (Exception e) {
                        System.err.printf("[WARN] Line %d with ID '%s' is damaged: %s. Returning null.\n",
                                lineNumber, searchId, e.getMessage());
                        return null; // Damaged record requested returns null
                    }
                }
                // Skip damaged lines gracefully and continue searching
            }
        }
        return null; // Not found
    }

    public List<BusPass> list(int routeNumber) throws IOException {
        List<BusPass> results = new ArrayList<>();
        if (!dataFile.exists()) return results;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    BusPass pass = BusPass.fromDelimitedString(line);
                    if (pass.getRouteNumber() == routeNumber) {
                        results.add(pass);
                    }
                } catch (Exception ignored) {
                    // Skip corrupted records and continue
                }
            }
        }
        return results;
    }
}
