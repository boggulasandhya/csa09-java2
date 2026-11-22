import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Task A4: Room containing a list of residents.
 */
public class Room implements Serializable {
    private static final long serialVersionUID = 201L;

    private int roomNumber;
    private int floor;
    private List<Resident> residents;

    public Room() {
        this.residents = new ArrayList<>();
    }

    public Room(int roomNumber, int floor) {
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.residents = new ArrayList<>();
    }

    public int getRoomNumber() { return roomNumber; }
    public int getFloor() { return floor; }
    public List<Resident> getResidents() { return residents; }
    public void addResident(Resident resident) { this.residents.add(resident); }

    @Override
    public String toString() {
        return String.format("Room[Number=%d, Floor=%d, TotalResidents=%d]", roomNumber, floor, residents.size());
    }
}
