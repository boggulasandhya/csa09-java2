package edu.simats.persistence.serialization;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a room containing residents.
 * Task A4 requirement.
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

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public List<Resident> getResidents() {
        return residents;
    }

    public void addResident(Resident resident) {
        this.residents.add(resident);
    }

    @Override
    public String toString() {
        return String.format("Room[Number=%d, Floor=%d, ResidentsCount=%d]", roomNumber, floor, residents.size());
    }
}
