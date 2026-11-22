package edu.simats.persistence.filestore;

import edu.simats.persistence.exception.PersistenceException;
import edu.simats.persistence.model.BusPass;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;

/**
 * Fixed-length record storage using RandomAccessFile.
 * Provides O(1) indexed direct seek access. Task A1 comparative evaluation requirement.
 * Record Layout (Fixed 128 bytes):
 * - passId: 10 bytes ASCII
 * - registerNumber: 16 bytes ASCII
 * - studentName: 32 bytes ASCII
 * - routeNumber: 4 bytes int
 * - boardingStop: 24 bytes ASCII
 * - validityDateEpochDay: 8 bytes long
 * - amountPaid: 8 bytes double
 * - padding/reserved: 26 bytes
 * Total: 128 bytes per record.
 */
public class RandomAccessPassStore {

    public static final int RECORD_SIZE = 128;
    private final File dataFile;

    public RandomAccessPassStore(File dataFile) {
        this.dataFile = dataFile;
    }

    /**
     * Appends a fixed-length record at the end of the file.
     */
    public synchronized void append(BusPass pass) throws PersistenceException {
        try (RandomAccessFile raf = new RandomAccessFile(dataFile, "rw")) {
            raf.seek(raf.length());
            writeRecord(raf, pass);
        } catch (IOException e) {
            throw new PersistenceException("Failed to append fixed record: " + e.getMessage(), e);
        }
    }

    /**
     * Reads record at 0-based record index in O(1) time.
     */
    public BusPass readRecordAt(int index) throws PersistenceException {
        if (!dataFile.exists()) return null;
        try (RandomAccessFile raf = new RandomAccessFile(dataFile, "r")) {
            long position = (long) index * RECORD_SIZE;
            if (position + RECORD_SIZE > raf.length()) {
                return null;
            }
            raf.seek(position);
            return readRecord(raf);
        } catch (IOException e) {
            throw new PersistenceException("Failed to read record at index " + index + ": " + e.getMessage(), e);
        }
    }

    /**
     * Total number of fixed records in the file.
     */
    public int getRecordCount() throws PersistenceException {
        if (!dataFile.exists()) return 0;
        try (RandomAccessFile raf = new RandomAccessFile(dataFile, "r")) {
            return (int) (raf.length() / RECORD_SIZE);
        } catch (IOException e) {
            throw new PersistenceException("Failed to get record count: " + e.getMessage(), e);
        }
    }

    private void writeRecord(RandomAccessFile raf, BusPass pass) throws IOException {
        byte[] buffer = new byte[RECORD_SIZE];
        Arrays.fill(buffer, (byte) 0);

        putFixedString(buffer, 0, 10, pass.getPassId());
        putFixedString(buffer, 10, 16, pass.getRegisterNumber());
        putFixedString(buffer, 26, 32, pass.getStudentName());

        // routeNumber (4 bytes)
        int route = pass.getRouteNumber();
        buffer[58] = (byte) (route >> 24);
        buffer[59] = (byte) (route >> 16);
        buffer[60] = (byte) (route >> 8);
        buffer[61] = (byte) (route);

        putFixedString(buffer, 62, 24, pass.getBoardingStop());

        // epochDay (8 bytes)
        long epoch = pass.getValidityDate().toEpochDay();
        for (int i = 0; i < 8; i++) {
            buffer[86 + i] = (byte) (epoch >> ((7 - i) * 8));
        }

        // amount (8 bytes double)
        long bits = Double.doubleToLongBits(pass.getAmountPaid());
        for (int i = 0; i < 8; i++) {
            buffer[94 + i] = (byte) (bits >> ((7 - i) * 8));
        }

        raf.write(buffer);
    }

    private BusPass readRecord(RandomAccessFile raf) throws IOException {
        byte[] buffer = new byte[RECORD_SIZE];
        raf.readFully(buffer);

        String passId = getFixedString(buffer, 0, 10);
        String regNo = getFixedString(buffer, 10, 16);
        String name = getFixedString(buffer, 26, 32);

        int route = ((buffer[58] & 0xFF) << 24) |
                ((buffer[59] & 0xFF) << 16) |
                ((buffer[60] & 0xFF) << 8) |
                (buffer[61] & 0xFF);

        String stop = getFixedString(buffer, 62, 24);

        long epoch = 0;
        for (int i = 0; i < 8; i++) {
            epoch = (epoch << 8) | (buffer[86 + i] & 0xFF);
        }

        long bits = 0;
        for (int i = 0; i < 8; i++) {
            bits = (bits << 8) | (buffer[94 + i] & 0xFF);
        }
        double amount = Double.longBitsToDouble(bits);

        return new BusPass(passId, regNo, name, route, stop, LocalDate.ofEpochDay(epoch), amount);
    }

    private void putFixedString(byte[] buffer, int offset, int length, String val) {
        if (val == null) return;
        byte[] bytes = val.getBytes(StandardCharsets.US_ASCII);
        int copyLen = Math.min(bytes.length, length);
        System.arraycopy(bytes, 0, buffer, offset, copyLen);
    }

    private String getFixedString(byte[] buffer, int offset, int length) {
        int end = offset;
        while (end < offset + length && buffer[end] != 0) {
            end++;
        }
        return new String(buffer, offset, end - offset, StandardCharsets.US_ASCII).trim();
    }
}
