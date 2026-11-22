import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Task A2 / Task B1: Line Counter comparing unbuffered byte-by-byte,
 * buffered chunk reading, and NIO Files.readAllLines().
 */
public final class LineCounter {

    private LineCounter() {}

    public static long countLinesUnbuffered(File file) throws IOException {
        long count = 0;
        try (InputStream in = new FileInputStream(file)) {
            int b;
            while ((b = in.read()) != -1) {
                if (b == '\n') {
                    count++;
                }
            }
        }
        return count;
    }

    public static long countLinesBuffered(File file, int bufferSize) throws IOException {
        long count = 0;
        byte[] buffer = new byte[bufferSize];
        try (InputStream in = new BufferedInputStream(new FileInputStream(file), bufferSize)) {
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                for (int i = 0; i < bytesRead; i++) {
                    if (buffer[i] == '\n') {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public static long countLinesReadAllLines(File file) throws IOException {
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        return lines.size();
    }
}
