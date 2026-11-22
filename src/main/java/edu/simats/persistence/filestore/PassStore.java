package edu.simats.persistence.filestore;

import edu.simats.persistence.exception.PersistenceException;
import edu.simats.persistence.model.BusPass;
import edu.simats.persistence.util.ValidationUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Delimited text file store for BusPass records.
 * Resilient against damaged records, missing files, and partial writes.
 * Satisfies Task A1 and Task B1 (including TODO 1 completion).
 */
public class PassStore {

    private final File dataFile;

    public PassStore(File dataFile) {
        this.dataFile = dataFile;
    }

    public File getDataFile() {
        return dataFile;
    }

    /**
     * Appends a new bus pass record to the delimited file.
     * Uses atomic write-flush pattern to prevent partial writes.
     */
    public synchronized void add(BusPass pass) throws PersistenceException {
        ValidationUtils.validateBusPass(pass);
        File parent = dataFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(dataFile, true), StandardCharsets.UTF_8))) {
            writer.write(pass.toDelimitedString());
            writer.newLine();
            writer.flush(); // ensure physical flush to OS buffer
        } catch (IOException e) {
            throw new PersistenceException("Failed to add pass record: " + e.getMessage(), e);
        }
    }

    /**
     * Safely updates or rewrites file using an atomic temp file swap.
     * Prevents file corruption during power failures.
     */
    public synchronized void atomicSaveAll(List<BusPass> passes) throws PersistenceException {
        File parent = dataFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        File tempFile = new File(dataFile.getAbsolutePath() + ".tmp");
        try {
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(tempFile), StandardCharsets.UTF_8))) {
                for (BusPass pass : passes) {
                    writer.write(pass.toDelimitedString());
                    writer.newLine();
                }
                writer.flush();
            }
            // Atomic move replaces target file safely
            Files.move(tempFile.toPath(), dataFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            if (tempFile.exists()) {
                tempFile.delete();
            }
            throw new PersistenceException("Atomic save failed: " + e.getMessage(), e);
        }
    }

    /**
     * TODO 1 IMPLEMENTATION (Task B1):
     * Reads line by line, skips damaged lines gracefully, logs warnings,
     * and returns the matching record when found.
     * Returns null if not found or if the requested ID record is corrupt.
     */
    public BusPass find(String passId) throws PersistenceException {
        if (passId == null || passId.trim().isEmpty()) {
            return null;
        }
        if (!dataFile.exists()) {
            return null;
        }

        String searchId = passId.trim();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue; // Skip blank lines gracefully
                }

                String[] parts = line.split(",", -1);
                // Check if line contains sufficient fields
                if (parts.length < 1) {
                    continue;
                }

                String currentId = parts[0].trim();

                // If this is the record we want, attempt to parse it
                if (currentId.equalsIgnoreCase(searchId)) {
                    try {
                        return BusPass.fromDelimitedString(line);
                    } catch (Exception e) {
                        System.err.printf("[WARN] Line %d with ID '%s' is damaged: %s. Returning null for corrupted record.\n",
                                lineNumber, searchId, e.getMessage());
                        return null; // Corrupted line requested returns null as expected
                    }
                }

                // If not the target record, continue scanning without crashing if this line is corrupt
            }
        } catch (IOException e) {
            throw new PersistenceException("Error reading data file during find(): " + e.getMessage(), e);
        }
        return null; // ID not found
    }

    /**
     * Lists all passes matching the specified route number.
     * Skips corrupted records and aggregates valid passes.
     */
    public List<BusPass> list(int routeNumber) throws PersistenceException {
        List<BusPass> results = new ArrayList<>();
        if (!dataFile.exists()) {
            return results;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            int damagedCount = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    BusPass pass = BusPass.fromDelimitedString(line);
                    if (pass.getRouteNumber() == routeNumber) {
                        results.add(pass);
                    }
                } catch (Exception e) {
                    damagedCount++;
                    // Non-terminating warning: continues scanning remaining lines
                }
            }
            if (damagedCount > 0) {
                System.out.printf("[INFO] list(route=%d) scanned %d lines, skipped %d damaged lines.\n",
                        routeNumber, lineNumber, damagedCount);
            }
        } catch (IOException e) {
            throw new PersistenceException("Error scanning data file for route: " + e.getMessage(), e);
        }
        return results;
    }

    /**
     * Reads all valid passes from the file.
     */
    public List<BusPass> findAllValid() throws PersistenceException {
        List<BusPass> passes = new ArrayList<>();
        if (!dataFile.exists()) {
            return passes;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    passes.add(BusPass.fromDelimitedString(line));
                } catch (Exception ignored) {
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Failed to load valid passes: " + e.getMessage(), e);
        }
        return passes;
    }
}
