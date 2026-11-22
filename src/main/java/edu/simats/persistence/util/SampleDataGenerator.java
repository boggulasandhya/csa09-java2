package edu.simats.persistence.util;

import edu.simats.persistence.model.BusPass;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Data synthesis utility for generating benchmark files (1MB, 10MB, 50MB,
 * 1,000 to 100,000 passes, and adversarial corrupted records).
 */
public final class SampleDataGenerator {

    private static final String[] FIRST_NAMES = {"Aarav", "Diya", "Kavya", "Rahul", "Priya", "Vikram", "Sneha", "Rohan", "Ananya", "Aditya"};
    private static final String[] LAST_NAMES = {"Sharma", "Patel", "Sundaram", "Reddy", "Nair", "Iyer", "Verma", "Menon", "Gupta", "Rao"};
    private static final String[] STOPS = {"Tambaram", "Chromepet", "Pallavaram", "Guindy", "Koyambedu", "Poonamallee", "Avadi", "Central"};
    private static final int[] ROUTES = {101, 102, 103, 104, 105, 106, 107, 108, 109, 110};

    private SampleDataGenerator() {
    }

    /**
     * Generates a list of valid BusPass records.
     */
    public static List<BusPass> generatePasses(int count) {
        List<BusPass> list = new ArrayList<>(count);
        Random random = new Random(42); // deterministic seed for reproducibility
        LocalDate baseDate = LocalDate.now().plusMonths(6);

        for (int i = 1; i <= count; i++) {
            String passId = String.format("P%05d", i);
            String regNo = String.format("RA2411003%05d", i);
            String name = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)] + " " +
                    LAST_NAMES[random.nextInt(LAST_NAMES.length)];
            int route = ROUTES[random.nextInt(ROUTES.length)];
            String stop = STOPS[random.nextInt(STOPS.length)];
            LocalDate validity = baseDate.plusDays(random.nextInt(30));
            double amount = 15000.0 + (random.nextInt(50) * 100.0);

            list.add(new BusPass(passId, regNo, name, route, stop, validity, amount));
        }
        return list;
    }

    /**
     * Writes pass records to a delimited text file.
     */
    public static void writeToFile(List<BusPass> passes, File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (BusPass pass : passes) {
                writer.write(pass.toDelimitedString());
                writer.newLine();
            }
        }
    }

    /**
     * Generates an attendance log file of approximately the target size in Megabytes.
     */
    public static File generateLogFile(File destination, int targetSizeMB) throws IOException {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        long targetBytes = (long) targetSizeMB * 1024L * 1024L;
        String template = "2026-11-22 08:30:%02d.123 [INFO] CampusGateLogger - Student RA24110030%04d boarded Route %d at Stop Tambaram\n";

        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(destination))) {
            long written = 0;
            int counter = 0;
            while (written < targetBytes) {
                counter++;
                String line = String.format(template, counter % 60, counter % 9999, 100 + (counter % 10));
                byte[] bytes = line.getBytes(StandardCharsets.UTF_8);
                bos.write(bytes);
                written += bytes.length;
            }
        }
        return destination;
    }

    /**
     * Generates an adversarial test file with intentional corruptions:
     * - Malformed line count
     * - Non-numeric amount
     * - Blank lines
     * - Incomplete partial write
     */
    public static void generateAdversarialFile(File destination) throws IOException {
        File parent = destination.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(destination), StandardCharsets.UTF_8))) {

            // 1. Normal valid record
            writer.write("P1001,RA2411003010001,Aarav Sharma,104,Tambaram,2026-12-31,18500.00\n");

            // 2. Corrupted record with missing fields (expected in assignment spec: P1002 damaged line)
            writer.write("P1002,DAMAGED_RECORD_MISSING_FIELDS\n");

            // 3. Normal valid record following corrupted record (expected in assignment spec: P1003 found)
            writer.write("P1003,RA2411003010003,Kavya Sundaram,104,Chromepet,2026-12-31,17000.00\n");

            // 4. Empty line
            writer.write("\n");

            // 5. Corrupted record with non-numeric amount
            writer.write("P1004,RA2411003010004,Rahul Verma,105,Guindy,2026-12-31,INVALID_AMOUNT\n");

            // 6. Corrupted record with negative amount
            writer.write("P1005,RA2411003010005,Sneha Nair,106,Central,2026-12-31,-500.00\n");

            // 7. Normal valid record
            writer.write("P1006,RA2411003010006,Diya Patel,104,Tambaram,2026-12-31,18500.00\n");

            // 8. Incomplete write (simulating power failure mid-record)
            writer.write("P1007,RA2411003010007,Incomplet");
        }
    }
}
