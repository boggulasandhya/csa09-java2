import java.io.*;
import java.sql.Connection;

/**
 * Task A4: Resident with transient fields and serialVersionUID.
 */
public class Resident implements Serializable {
    private static final long serialVersionUID = 301L;

    private String name;
    private String registerNumber;
    private int roomNumber;

    // Transient fields: excluded from serialization for security and runtime state validity
    private transient String password;
    private transient Connection liveConnection;

    // Schema evolution field: added after initial release
    private String emergencyContact;

    public Resident() {}

    public Resident(String name, String registerNumber, int roomNumber, String password, Connection liveConnection) {
        this.name = name;
        this.registerNumber = registerNumber;
        this.roomNumber = roomNumber;
        this.password = password;
        this.liveConnection = liveConnection;
        this.emergencyContact = "NOT_SPECIFIED";
    }

    public String getName() { return name; }
    public String getRegisterNumber() { return registerNumber; }
    public int getRoomNumber() { return roomNumber; }
    public String getPassword() { return password; }
    public Connection getLiveConnection() { return liveConnection; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }

    private void writeObject(ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();
    }

    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        this.password = null;
        this.liveConnection = null;
        if (this.emergencyContact == null) {
            this.emergencyContact = "LEGACY_DEFAULT";
        }
    }

    @Override
    public String toString() {
        return String.format("Resident[Name='%s', RegNo='%s', Room=%d, PasswordPresent=%b, ConnectionActive=%b, EmergencyContact='%s']",
                name, registerNumber, roomNumber, (password != null), (liveConnection != null), emergencyContact);
    }
}
