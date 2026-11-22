package edu.simats.persistence.serialization;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Root aggregate entity representing a University Hostel.
 * Serializing this object serializes the entire object graph (Hostel -> Rooms -> Residents).
 * Task A4 requirement.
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

    public String getHostelName() {
        return hostelName;
    }

    public void setHostelName(String hostelName) {
        this.hostelName = hostelName;
    }

    public String getCampusLocation() {
        return campusLocation;
    }

    public void setCampusLocation(String campusLocation) {
        this.campusLocation = campusLocation;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void addRoom(Room room) {
        this.rooms.add(room);
    }

    public int getTotalResidents() {
        int count = 0;
        for (Room r : rooms) {
            count += r.getResidents().size();
        }
        return count;
    }

    @Override
    public String toString() {
        return String.format("Hostel[Name='%s', Location='%s', TotalRooms=%d, TotalResidents=%d]",
                hostelName, campusLocation, rooms.size(), getTotalResidents());
    }
}
