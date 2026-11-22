import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Task01 Standalone Executable Runner.
 * Demonstrates:
 * 1. Delimited text store add, resilient find (P1003 found, P1002 damaged returns null), list by route.
 * 2. Binary store persistence with DataOutputStream.
 */
public class Task01Runner {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   TASK 01: BUS PASS FILE STORE (DELIMITED & BINARY) EXECUTION VERIFICATION");
        System.out.println("==========================================================================\n");

        File damagedFile = new File("Task01/data/damaged_passes.txt");
        File normalFile = new File("Task01/data/sample_passes.txt");
        File binFile = new File("Task01/data/sample_passes.bin");

        try {
            // Prepare sample test data
            PassStore damagedStore = new PassStore(damagedFile);

            System.out.println(">> Step 1: Testing Resilient Search on Dataset with Corrupted Line P1002:");
            BusPass passP1003 = damagedStore.find("P1003");
            System.out.println("Expected output for P1003: record found.");
            System.out.println("Actual output   for P1003: " + passP1003);

            BusPass passP1002 = damagedStore.find("P1002");
            System.out.println("\nExpected output for P1002: null for damaged line.");
            System.out.println("Actual output   for P1002: " + passP1002);

            BusPass passP9999 = damagedStore.find("P9999");
            System.out.println("\nExpected output for non-existent P9999: null.");
            System.out.println("Actual output   for P9999: " + passP9999);

            System.out.println("\n>> Step 2: Testing Add and Route Filtering (Route 104):");
            PassStore normalStore = new PassStore(normalFile);
            BusPass newPass = new BusPass("P1099", "RA2411003010099", "Divya Krishnan", 104, "Tambaram", LocalDate.parse("2026-12-31"), 18500.00);
            normalStore.add(newPass);
            System.out.println("Successfully added: " + newPass);

            List<BusPass> route104List = normalStore.list(104);
            System.out.println("Passes on Route 104 (total: " + route104List.size() + "):");
            for (BusPass p : route104List) {
                System.out.println("  - " + p);
            }

            System.out.println("\n>> Step 3: Testing Binary Storage using DataOutputStream:");
            BinaryPassStore binaryStore = new BinaryPassStore(binFile);
            binaryStore.add(newPass);
            BusPass retrievedBin = binaryStore.find("P1099");
            System.out.println("Retrieved from binary store: " + retrievedBin);

            System.out.println("\n>>> TASK 01 VERIFICATION COMPLETED SUCCESSFULLY <<<");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
