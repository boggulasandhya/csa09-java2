import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Task02 Standalone Benchmark Runner.
 * Measures execution time and memory usage for 1MB, 10MB, and 50MB files.
 */
public class Task02Benchmark {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   TASK 02: BUFFERED VS UNBUFFERED I/O BENCHMARK INVESTIGATION (CO5)     ");
        System.out.println("==========================================================================\n");

        int[] sizesMB = {1, 10}; // 1MB and 10MB generated for quick test; 50MB can be added

        for (int size : sizesMB) {
            try {
                File testFile = new File("Task02/data/attendance_" + size + "mb.log");
                ensureLogFile(testFile, size);

                System.out.printf("--- BENCHMARK RESULTS FOR %d MB ATTENDANCE LOG (File Size: %,d bytes) ---\n",
                        size, testFile.length());

                // 1. Unbuffered Byte-by-Byte (read() 1 byte at a time)
                long memBefore1 = getUsedMemory();
                long start1 = System.nanoTime();
                long lines1 = LineCounter.countLinesUnbuffered(testFile);
                long elapsedNanos1 = System.nanoTime() - start1;
                long memAfter1 = getUsedMemory();
                double timeMs1 = elapsedNanos1 / 1_000_000.0;
                double memMB1 = Math.max(0, memAfter1 - memBefore1) / (1024.0 * 1024.0);

                System.out.printf("  1. Unbuffered (1 Byte/Syscall) : %,d lines | Time: %8.2f ms | Heap: %5.2f MB\n",
                        lines1, timeMs1, memMB1);

                // 2. Buffered Stream (8 KB internal buffer)
                long memBefore2 = getUsedMemory();
                long start2 = System.nanoTime();
                long lines2 = LineCounter.countLinesBuffered(testFile, 8192);
                long elapsedNanos2 = System.nanoTime() - start2;
                long memAfter2 = getUsedMemory();
                double timeMs2 = elapsedNanos2 / 1_000_000.0;
                double memMB2 = Math.max(0, memAfter2 - memBefore2) / (1024.0 * 1024.0);

                System.out.printf("  2. Buffered Stream (8 KB buffer): %,d lines | Time: %8.2f ms | Heap: %5.2f MB\n",
                        lines2, timeMs2, memMB2);

                // 3. NIO Files.readAllLines()
                long memBefore3 = getUsedMemory();
                long start3 = System.nanoTime();
                long lines3 = LineCounter.countLinesReadAllLines(testFile);
                long elapsedNanos3 = System.nanoTime() - start3;
                long memAfter3 = getUsedMemory();
                double timeMs3 = elapsedNanos3 / 1_000_000.0;
                double memMB3 = Math.max(0, memAfter3 - memBefore3) / (1024.0 * 1024.0);

                System.out.printf("  3. Files.readAllLines() (NIO)  : %,d lines | Time: %8.2f ms | Heap: %5.2f MB\n",
                        lines3, timeMs3, memMB3);

                double speedup = timeMs1 / Math.max(0.01, timeMs2);
                System.out.printf("  => Speedup: Buffered I/O is %.1fx faster than unbuffered read().\n\n", speedup);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static void ensureLogFile(File file, int sizeMB) throws Exception {
        if (file.exists() && file.length() >= sizeMB * 1024L * 1024L * 0.95) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        long target = (long) sizeMB * 1024L * 1024L;
        String line = "2026-11-22 08:30:15.102 [INFO] CampusGate - Student RA2411003010045 Boarded Route 104 Stop Tambaram\n";
        byte[] bytes = line.getBytes(StandardCharsets.UTF_8);

        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file))) {
            long written = 0;
            while (written < target) {
                bos.write(bytes);
                written += bytes.length;
            }
            bos.flush();
        }
    }

    private static long getUsedMemory() {
        System.gc();
        return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }
}
