package edu.simats.persistence;

import edu.simats.persistence.serialization.Hostel;
import edu.simats.persistence.serialization.Resident;
import edu.simats.persistence.serialization.Room;
import edu.simats.persistence.serialization.SerializationEngine;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class SerializationTest {

    @Test
    public void testTransientFieldsAreErasedAfterDeserialization() throws IOException, ClassNotFoundException {
        Hostel hostel = new Hostel("Nilgiri Hostel", "SIMATS Campus");
        Room room = new Room(101, 1);
        Resident resident = new Resident("Aarav Sharma", "RA2411003010001", 101, "TopSecretPassword", null);
        room.addResident(resident);
        hostel.addRoom(room);

        // Serialize to bytes
        byte[] bytes = SerializationEngine.serializeToBytes(hostel);
        assertTrue(bytes.length > 0);

        // Deserialize back
        Hostel restored = SerializationEngine.deserializeFromBytes(bytes, Hostel.class);
        assertNotNull(restored);
        assertEquals("Nilgiri Hostel", restored.getHostelName());

        Resident restoredResident = restored.getRooms().get(0).getResidents().get(0);
        assertEquals("Aarav Sharma", restoredResident.getName());
        assertEquals("RA2411003010001", restoredResident.getRegisterNumber());

        // Assert transient fields are null
        assertNull(restoredResident.getPassword(), "Transient password must be null after deserialization for security");
        assertNull(restoredResident.getLiveConnection(), "Transient Connection must be null after deserialization");
    }
}
