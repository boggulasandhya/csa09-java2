package edu.simats.persistence.filestore;

import edu.simats.persistence.exception.PersistenceException;
import edu.simats.persistence.model.BusPass;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Binary file store utilizing DataOutputStream and DataInputStream.
 * Compact format without delimiter parsing overhead. Task A1 requirement.
 */
public class BinaryPassStore {

    private final File binaryFile;

    public BinaryPassStore(File binaryFile) {
        this.binaryFile = binaryFile;
    }

    /**
     * Appends a bus pass to the binary store using DataOutputStream.
     */
    public synchronized void add(BusPass pass) throws PersistenceException {
        File parent = binaryFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(
                new FileOutputStream(binaryFile, true)))) {
            writePassRecord(dos, pass);
            dos.flush();
        } catch (IOException e) {
            throw new PersistenceException("Failed to write binary record: " + e.getMessage(), e);
        }
    }

    /**
     * Finds a pass by ID by sequentially reading binary records.
     */
    public BusPass find(String passId) throws PersistenceException {
        if (!binaryFile.exists() || passId == null) {
            return null;
        }
        try (DataInputStream dis = new DataInputStream(new BufferedInputStream(
                new FileInputStream(binaryFile)))) {
            while (dis.available() > 0) {
                BusPass pass = readPassRecord(dis);
                if (pass != null && pass.getPassId().equalsIgnoreCase(passId.trim())) {
                    return pass;
                }
            }
        } catch (EOFException ignored) {
            // Reached clean EOF
        } catch (IOException e) {
            throw new PersistenceException("Error reading binary file: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Lists all passes matching the specified route.
     */
    public List<BusPass> list(int routeNumber) throws PersistenceException {
        List<BusPass> list = new ArrayList<>();
        if (!binaryFile.exists()) {
            return list;
        }
        try (DataInputStream dis = new DataInputStream(new BufferedInputStream(
                new FileInputStream(binaryFile)))) {
            while (dis.available() > 0) {
                BusPass pass = readPassRecord(dis);
                if (pass != null && pass.getRouteNumber() == routeNumber) {
                    list.add(pass);
                }
            }
        } catch (EOFException ignored) {
        } catch (IOException e) {
            throw new PersistenceException("Error reading binary file: " + e.getMessage(), e);
        }
        return list;
    }

    private void writePassRecord(DataOutputStream dos, BusPass pass) throws IOException {
        dos.writeUTF(pass.getPassId());
        dos.writeUTF(pass.getRegisterNumber());
        dos.writeUTF(pass.getStudentName());
        dos.writeInt(pass.getRouteNumber());
        dos.writeUTF(pass.getBoardingStop());
        dos.writeLong(pass.getValidityDate().toEpochDay());
        dos.writeDouble(pass.getAmountPaid());
    }

    private BusPass readPassRecord(DataInputStream dis) throws IOException {
        String passId = dis.readUTF();
        String regNo = dis.readUTF();
        String name = dis.readUTF();
        int route = dis.readInt();
        String stop = dis.readUTF();
        long epochDay = dis.readLong();
        double amount = dis.readDouble();
        return new BusPass(passId, regNo, name, route, stop, LocalDate.ofEpochDay(epochDay), amount);
    }
}
