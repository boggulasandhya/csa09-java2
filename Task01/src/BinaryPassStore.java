import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Task A1: Binary File Store using DataOutputStream and DataInputStream.
 */
public class BinaryPassStore {

    private final File binaryFile;

    public BinaryPassStore(File binaryFile) {
        this.binaryFile = binaryFile;
    }

    public synchronized void add(BusPass pass) throws IOException {
        File parent = binaryFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(
                new FileOutputStream(binaryFile, true)))) {
            dos.writeUTF(pass.getPassId());
            dos.writeUTF(pass.getRegisterNumber());
            dos.writeUTF(pass.getStudentName());
            dos.writeInt(pass.getRouteNumber());
            dos.writeUTF(pass.getBoardingStop());
            dos.writeLong(pass.getValidityDate().toEpochDay());
            dos.writeDouble(pass.getAmountPaid());
            dos.flush();
        }
    }

    public BusPass find(String passId) throws IOException {
        if (!binaryFile.exists() || passId == null) return null;

        try (DataInputStream dis = new DataInputStream(new BufferedInputStream(
                new FileInputStream(binaryFile)))) {
            while (dis.available() > 0) {
                String id = dis.readUTF();
                String reg = dis.readUTF();
                String name = dis.readUTF();
                int route = dis.readInt();
                String stop = dis.readUTF();
                long epoch = dis.readLong();
                double amount = dis.readDouble();

                if (id.equalsIgnoreCase(passId.trim())) {
                    return new BusPass(id, reg, name, route, stop, LocalDate.ofEpochDay(epoch), amount);
                }
            }
        } catch (EOFException ignored) {}
        return null;
    }
}
