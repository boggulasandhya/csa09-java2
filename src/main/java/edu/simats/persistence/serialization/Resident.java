package edu.simats.persistence.serialization;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.sql.Connection;

/**
 * Represents a hostel resident student.
 * Contains transient fields: password (sensitive credential) and Connection (unserializable OS/network socket).
 * Task A4 requirement.
 */
public class Resident implements Serializable {
    private static final long serialVersionUID = 301L;

    private String name;
    private String registerNumber;
    private int roomNumber;

    // Transient fields: excluded from default serialization
    private transient String password;
    private transient Connection liveConnection;

    // Field added for schema evolution & backward compatibility testing
    private String emergencyContact;

    public Resident() {
    }

    public Resident(String name, String registerNumber, int roomNumber, String password, Connection liveConnection) {
        this.name = name;
        this.registerNumber = registerNumber;
        this.roomNumber = roomNumber;
        this.password = password;
        this.liveConnection = liveConnection;
        this.emergencyContact = "NOT_SPECIFIED";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegisterNumber() {
        return registerNumber;
    }

    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Connection getLiveConnection() {
        return liveConnection;
    }

    public void setLiveConnection(Connection liveConnection) {
        this.liveConnection = liveConnection;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    /**
     * Custom serialization handling to ensure safety.
     */
    private void writeObject(ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();
        // Do NOT write password or liveConnection
    }

    /**
     * Custom deserialization handling to ensure graceful defaults.
     */
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();
        // Transient fields automatically restore to null
        this.password = null;
        this.liveConnection = null;
        if (this.emergencyContact == null) {
            this.emergencyContact = "LEGACY_DATA";
        }
    }

    @Override
    public String toString() {
        return String.format("Resident[Name='%s', RegNo='%s', Room=%d, PasswordPresent=%b, ConnectionActive=%b, EmergencyContact='%s']",
                name, registerNumber, roomNumber, (password != null), (liveConnection != null), emergencyContact);
    }
}
