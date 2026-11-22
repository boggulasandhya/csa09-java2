import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Task A4: Root aggregate Hostel object.
 */
public class Hostel implements Serializable {
    private static final long serialVersionUID = 101L;

    private String hostelName;
    private String campusLocation;
    private List<Room> rooms;

    public Hostel() {
        this.rooms = new ArrayList<>();
    }

    public Hostel(String hostelName, String campusLocation) {
        this.hostelName = hostelName;
        this.campusLocation = campusLocation;
        this.rooms = new ArrayList<>();
    }

    public String getHostelName() { return hostelName; }
    public String getCampusLocation() { return campusLocation; }
    public List<Room> getRooms() { return rooms; }
    public void addRoom(Room room) { this.rooms.add(room); }

    @Override
    public String toString() {
        return String.format("Hostel[Name='%s', Campus='%s', Rooms=%d]", hostelName, campusLocation, rooms.size());
    }
}
