package edu.simats.persistence.filestore;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Line counting implementations for Task A2 buffered I/O analysis:
 * 1. Unbuffered byte-at-a-time (read() calls every single byte)
 * 2. Buffered line counter (BufferedInputStream / byte array buffer)
 * 3. Files.readAllLines() (NIO full heap load)
 */
public final class LineCounter {

    private LineCounter() {
    }

    /**
     * Unbuffered byte-at-a-time line counter.
     * Makes 1 read() invocation per byte, causing a context switch / syscall per byte.
     */
    public static long countLinesUnbuffered(File file) throws IOException {
        long lines = 0;
        try (InputStream in = new FileInputStream(file)) {
            int b;
            while ((b = in.read()) != -1) {
                if (b == '\n') {
                    lines++;
                }
            }
        }
        return lines;
    }

    /**
     * Buffered line counter using an internal byte array buffer (e.g. 8KB or 64KB).
     * Greatly reduces OS syscalls.
     */
    public static long countLinesBuffered(File file, int bufferSize) throws IOException {
        long lines = 0;
        byte[] buffer = new byte[bufferSize];
        try (InputStream in = new BufferedInputStream(new FileInputStream(file), bufferSize)) {
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                for (int i = 0; i < bytesRead; i++) {
                    if (buffer[i] == '\n') {
                        lines++;
                    }
                }
            }
        }
        return lines;
    }

    /**
     * High-level Java NIO Files.readAllLines().
     * Reads all lines directly into heap memory as a List<String>.
     */
    public static long countLinesReadAllLines(File file) throws IOException {
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        return lines.size();
    }
}
