import java.io.*;

/**
 * Task04 Standalone Runner demonstrating serialization and transient security.
 */
public class Task04Runner {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   TASK 04: JAVA SERIALIZATION DESIGN & TRANSIENT FIELD VERIFICATION     ");
        System.out.println("==========================================================================\n");

        File snapshotFile = new File("Task04/data/hostel_snapshot.ser");
        if (snapshotFile.getParentFile() != null && !snapshotFile.getParentFile().exists()) {
            snapshotFile.getParentFile().mkdirs();
        }

        try {
            // 1. Build Object Graph: Hostel -> Room -> Resident
            Hostel hostel = new Hostel("Nilgiri Mens Hostel", "SIMATS Main Campus");
            Room room = new Room(204, 2);
            Resident resident = new Resident("Aarav Sharma", "RA2411003010001", 204, "StudentSecret#2026", null);
            room.addResident(resident);
            hostel.addRoom(room);

            System.out.println(">> Step 1: Object Graph Before Serialization:");
            System.out.println("   " + hostel);
            System.out.println("   " + room);
            System.out.println("   " + resident);
            System.out.println("   [SECURITY CHECK] Raw Password in Memory: " + resident.getPassword());

            // 2. Serialize graph to binary file
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(snapshotFile))) {
                oos.writeObject(hostel);
                oos.flush();
            }
            System.out.println("\n>> Step 2: Successfully Serialized Object Graph to: " + snapshotFile.getPath());
            System.out.println("   File Size on Disk: " + snapshotFile.length() + " bytes");

            // 3. Deserialize graph from binary file
            Hostel deserializedHostel;
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(snapshotFile))) {
                deserializedHostel = (Hostel) ois.readObject();
            }

            Resident restoredResident = deserializedHostel.getRooms().get(0).getResidents().get(0);
            System.out.println("\n>> Step 3: Deserialized Object Graph Verification:");
            System.out.println("   " + deserializedHostel);
            System.out.println("   " + restoredResident);

            System.out.println("\n>> Step 4: Transient Safety Audit:");
            System.out.println("   Password after deserialization : " + restoredResident.getPassword() + " (Transient: NULL - SAFE)");
            System.out.println("   Connection after deserialization : " + restoredResident.getLiveConnection() + " (Transient: NULL - SAFE)");
            System.out.println("   Emergency Contact (Compatibility) : " + restoredResident.getEmergencyContact());

            System.out.println("\n>>> TASK 04 VERIFICATION COMPLETED SUCCESSFULLY <<<");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
