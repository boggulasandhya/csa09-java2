package edu.simats.persistence;

import edu.simats.persistence.dao.BusPassDao;
import edu.simats.persistence.dao.StudentDao;
import edu.simats.persistence.filestore.BinaryPassStore;
import edu.simats.persistence.filestore.LineCounter;
import edu.simats.persistence.filestore.PassStore;
import edu.simats.persistence.filestore.RandomAccessPassStore;
import edu.simats.persistence.model.BusPass;
import edu.simats.persistence.model.Student;
import edu.simats.persistence.serialization.Hostel;
import edu.simats.persistence.serialization.Resident;
import edu.simats.persistence.serialization.Room;
import edu.simats.persistence.serialization.SerializationEngine;
import edu.simats.persistence.service.MigrationTool;
import edu.simats.persistence.service.PassLoader;
import edu.simats.persistence.service.SafeLoginService;
import edu.simats.persistence.service.UnsafeLoginService;
import edu.simats.persistence.service.WalletTransactionService;
import edu.simats.persistence.util.BenchmarkingTimer;
import edu.simats.persistence.util.DatabaseManager;
import edu.simats.persistence.util.SampleDataGenerator;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Main Entry Point and Benchmark Orchestrator for
 * Campus Bus Pass Data Persistence Engineering System (CO5 - Assignment 5).
 */
public class Main {

    public static void main(String[] args) {
        String command = (args != null && args.length > 0) ? args[0].toLowerCase() : "all";

        System.out.println("==========================================================================");
        System.out.println("     CAMPUS BUS PASS DATA PERSISTENCE ENGINEERING SYSTEM - CO5           ");
        System.out.println("==========================================================================");
        System.out.println("Java Version        : " + System.getProperty("java.version"));
        System.out.println("Database Reachable  : " + DatabaseManager.isDatabaseReachable());
        System.out.println("Selected Module     : " + command.toUpperCase());
        System.out.println("==========================================================================\n");

        try {
            switch (command) {
                case "task1", "a1", "b1" -> runTask01();
                case "task2", "a2" -> runTask02();
                case "task3", "a3" -> runTask03();
                case "task4", "a4" -> runTask04();
                case "task5", "a5", "b2" -> runTask05();
                case "task6", "b3", "b4" -> runTask06();
                case "all" -> {
                    runTask01();
                    runTask02();
                    runTask03();
                    runTask04();
                    runTask05();
                    runTask06();
                }
                default -> {
                    System.out.println("Unknown command: " + command);
                    System.out.println("Available commands: task1, task2, task3, task4, task5, task6, all");
                }
            }
        } catch (Exception e) {
            System.err.println("Fatal execution error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void runTask01() throws Exception {
        System.out.println("\n>>> [TASK 01 / A1 & B1] BUS-PASS FILE STORE & RESILIENT PARSER <<<");
        File textFile = new File("Task01/data/sample_passes.txt");
        File binaryFile = new File("Task01/data/sample_passes.bin");
        File damagedFile = new File("Task01/data/damaged_passes.txt");
        File rafFile = new File("Task01/data/sample_passes.dat");

        // 1. Generate adversarial data file containing damaged P1002 and valid P1003
        SampleDataGenerator.generateAdversarialFile(damagedFile);
        PassStore damagedStore = new PassStore(damagedFile);

        System.out.println("Testing find() on damaged dataset (Expected: P1003 found, P1002 returns null):");
        BusPass p1003 = damagedStore.find("P1003");
        System.out.println("  Search ID 'P1003': " + (p1003 != null ? p1003 : "NULL"));

        BusPass p1002 = damagedStore.find("P1002");
        System.out.println("  Search ID 'P1002' (Damaged line): " + (p1002 != null ? p1002 : "NULL (Handled Gracefully)"));

        BusPass pNonExistent = damagedStore.find("P9999");
        System.out.println("  Search ID 'P9999' (Non-existent): " + (pNonExistent != null ? pNonExistent : "NULL"));

        // 2. Delimited text add, find, and list
        PassStore store = new PassStore(textFile);
        BusPass newPass = new BusPass("P1010", "RA2411003010010", "Ananya Reddy", 104, "Tambaram", LocalDate.now().plusMonths(6), 18500.0);
        store.add(newPass);
        System.out.println("Added new record: " + store.find("P1010"));

        List<BusPass> route104 = store.list(104);
        System.out.printf("List passes for route 104: %d found.\n", route104.size());

        // 3. Binary Store add & find
        BinaryPassStore binStore = new BinaryPassStore(binaryFile);
        binStore.add(newPass);
        System.out.println("Binary Store retrieved: " + binStore.find("P1010"));

        // 4. Fixed-length RandomAccessFile Store
        RandomAccessPassStore rafStore = new RandomAccessPassStore(rafFile);
        rafStore.append(newPass);
        System.out.println("RandomAccessFile Store record count: " + rafStore.getRecordCount());
        System.out.println("RandomAccessFile O(1) indexed read: " + rafStore.readRecordAt(0));
    }

    public static void runTask02() throws Exception {
        System.out.println("\n>>> [TASK 02 / A2] BUFFERED VS UNBUFFERED I/O BENCHMARK <<<");
        File logFile = new File("Task02/data/attendance_benchmark_1mb.log");
        SampleDataGenerator.generateLogFile(logFile, 1); // 1 MB test log for fast verification

        BenchmarkingTimer t1 = new BenchmarkingTimer();
        t1.start();
        long linesUnbuffered = LineCounter.countLinesUnbuffered(logFile);
        t1.stop();
        System.out.printf("1. Unbuffered Byte-by-Byte : %,d lines | %s\n", linesUnbuffered, t1);

        BenchmarkingTimer t2 = new BenchmarkingTimer();
        t2.start();
        long linesBuffered = LineCounter.countLinesBuffered(logFile, 8192);
        t2.stop();
        System.out.printf("2. Buffered (8 KB buffer)  : %,d lines | %s\n", linesBuffered, t2);

        BenchmarkingTimer t3 = new BenchmarkingTimer();
        t3.start();
        long linesNio = LineCounter.countLinesReadAllLines(logFile);
        t3.stop();
        System.out.printf("3. Files.readAllLines()    : %,d lines | %s\n", linesNio, t3);

        double speedup = t1.getElapsedMillis() / Math.max(0.001, t2.getElapsedMillis());
        System.out.printf("--> Performance Gain: Buffered I/O is %.1fx faster than unbuffered byte reads!\n", speedup);
    }

    public static void runTask03() throws Exception {
        System.out.println("\n>>> [TASK 03 / A3] GENERIC DAO PATTERN & OBJECT MAPPING <<<");
        StudentDao studentDao = new StudentDao();
        Student s = new Student("S105", "RA2411003010099", "Vikram Menon", "Computer Science", "vikram@simats.edu", 9.40);

        studentDao.insert(s);
        System.out.println("Inserted Student via DAO: " + s);

        Optional<Student> fetched = studentDao.findById("S105");
        System.out.println("Retrieved Student by ID : " + fetched.orElse(null));

        s.setCgpa(9.65);
        studentDao.update(s);
        System.out.println("Updated Student CGPA    : " + studentDao.findById("S105").orElse(null));

        BusPassDao passDao = new BusPassDao();
        BusPass pass = new BusPass("P1050", s.getRegisterNumber(), s.getFullName(), 105, "Guindy", LocalDate.now().plusMonths(6), 16000.0);
        passDao.insert(pass);
        System.out.println("Inserted BusPass via DAO: " + passDao.findById("P1050").orElse(null));
    }

    public static void runTask04() throws Exception {
        System.out.println("\n>>> [TASK 04 / A4] SERIALIZATION ENGINE & TRANSIENT SECURITY <<<");
        File serFile = new File("Task04/data/hostel_snapshot.ser");

        Hostel hostel = new Hostel("Nilgiri Mens Hostel", "SIMATS Main Campus");
        Room room = new Room(302, 3);
        Resident resident = new Resident("Aarav Sharma", "RA2411003010001", 302, "SecretPass#123", null);
        room.addResident(resident);
        hostel.addRoom(room);

        System.out.println("Before Serialization: " + resident);
        System.out.println("Password plain value: '" + resident.getPassword() + "'");

        SerializationEngine.serializeToFile(hostel, serFile);
        System.out.println("Serialized object graph to: " + serFile.getPath());

        Hostel restoredHostel = SerializationEngine.deserializeFromFile(serFile, Hostel.class);
        Resident restoredResident = restoredHostel.getRooms().get(0).getResidents().get(0);

        System.out.println("After Deserialization : " + restoredResident);
        System.out.println("Restored Password     : " + restoredResident.getPassword() + " (TRANSIENT PROTECTED: null)");
        System.out.println("Restored Connection   : " + restoredResident.getLiveConnection() + " (TRANSIENT PROTECTED: null)");
    }

    public static void runTask05() throws Exception {
        System.out.println("\n>>> [TASK 05 / A5 & B2] SECURITY, ADVERSARIAL TESTING & TRANSACTIONS <<<");

        // 1. SQL Injection demonstration
        UnsafeLoginService unsafe = new UnsafeLoginService();
        SafeLoginService safe = new SafeLoginService();

        String attackUsername = "' OR '1'='1";
        String dummyPassword = "anything";

        boolean unsafeResult = unsafe.authenticate(attackUsername, dummyPassword);
        System.out.println("1. Unsafe Login with injection [admin' OR '1'='1]: " +
                (unsafeResult ? "VULNERABLE (ACCESS GRANTED!)" : "REJECTED"));

        boolean safeResult = safe.authenticate(attackUsername, dummyPassword);
        System.out.println("2. Safe PreparedStatement with injection         : " +
                (safeResult ? "VULNERABLE" : "PROTECTED (ACCESS BLOCKED!)"));

        // 2. Transaction commit vs rollback
        WalletTransactionService walletService = new WalletTransactionService();
        WalletTransactionService.resetBalances();

        System.out.println("\nTesting Successful Transfer of ₹500 (Hostel -> Canteen):");
        walletService.transferFunds("W_HOSTEL", "W_CANTEEN", 500.0, false);

        System.out.println("\nTesting Forced Failure Halfway (Atomic Rollback Test):");
        walletService.transferFunds("W_HOSTEL", "W_CANTEEN", 500.0, true);
    }

    public static void runTask06() throws Exception {
        System.out.println("\n>>> [TASK 06 / B3 & B4] JDBC BATCH PERFORMANCE & MIGRATION TOOL <<<");
        PassLoader.printResultSetMetaData();
        MigrationTool.printDatabaseMetaData();

        // Mid-transaction failure rollback verification
        PassLoader loader = new PassLoader();
        List<BusPass> samplePasses = SampleDataGenerator.generatePasses(10);
        System.out.println("Verifying mid-batch transaction failure rollback test (TODO 1-3):");
        boolean rolledBack = loader.testMidTransactionFailureRollback(samplePasses);
        System.out.println("Halfway failure rollback result: " + (rolledBack ? "PASSED (0 rows corrupted)" : "FAILED"));

        // Migration Tool Runner
        File legacyFile = new File("Task06/data/campus_legacy_passes.txt");
        File errorReport = new File("Task06/data/migration_invalid_log.txt");
        SampleDataGenerator.generateAdversarialFile(legacyFile);

        MigrationTool migrator = new MigrationTool();
        MigrationTool.MigrationResult result = migrator.migrateFileToDatabase(legacyFile, errorReport);
        System.out.println("\nMigration Summary:");
        System.out.println("  " + result);
    }
}
