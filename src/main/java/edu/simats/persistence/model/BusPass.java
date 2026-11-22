package edu.simats.persistence.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain entity representing a university bus pass.
 * Conforms to SIMATS persistence specification CO5.
 */
public class BusPass implements Serializable {
    private static final long serialVersionUID = 1001L;

    private String passId;
    private String registerNumber;
    private String studentName;
    private int routeNumber;
    private String boardingStop;
    private LocalDate validityDate;
    private double amountPaid;

    public BusPass() {
    }

    public BusPass(String passId, String registerNumber, String studentName,
                   int routeNumber, String boardingStop, LocalDate validityDate, double amountPaid) {
        this.passId = passId;
        this.registerNumber = registerNumber;
        this.studentName = studentName;
        this.routeNumber = routeNumber;
        this.boardingStop = boardingStop;
        this.validityDate = validityDate;
        this.amountPaid = amountPaid;
    }

    public String getPassId() {
        return passId;
    }

    public void setPassId(String passId) {
        this.passId = passId;
    }

    public String getRegisterNumber() {
        return registerNumber;
    }

    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getRouteNumber() {
        return routeNumber;
    }

    public void setRouteNumber(int routeNumber) {
        this.routeNumber = routeNumber;
    }

    public String getBoardingStop() {
        return boardingStop;
    }

    public void setBoardingStop(String boardingStop) {
        this.boardingStop = boardingStop;
    }

    public LocalDate getValidityDate() {
        return validityDate;
    }

    public void setValidityDate(LocalDate validityDate) {
        this.validityDate = validityDate;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    /**
     * Converts entity to standard comma-delimited record representation.
     */
    public String toDelimitedString() {
        return String.format("%s,%s,%s,%d,%s,%s,%.2f",
                passId, registerNumber, studentName, routeNumber, boardingStop, validityDate, amountPaid);
    }

    /**
     * Parses a delimited record line into a BusPass object.
     * Throws IllegalArgumentException on format or numeric errors.
     */
    public static BusPass fromDelimitedString(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("Cannot parse empty or null line");
        }
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Invalid field count: expected 7, found " + parts.length);
        }
        String passId = parts[0].trim();
        String regNo = parts[1].trim();
        String name = parts[2].trim();
        int route = Integer.parseInt(parts[3].trim());
        String stop = parts[4].trim();
        LocalDate date = LocalDate.parse(parts[5].trim());
        double amount = Double.parseDouble(parts[6].trim());

        if (amount < 0) {
            throw new IllegalArgumentException("Amount paid cannot be negative: " + amount);
        }
        return new BusPass(passId, regNo, name, route, stop, date, amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BusPass busPass = (BusPass) o;
        return Objects.equals(passId, busPass.passId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passId);
    }

    @Override
    public String toString() {
        return String.format("BusPass[ID=%s, RegNo=%s, Name='%s', Route=%d, Stop='%s', ValidUntil=%s, Amount=₹%.2f]",
                passId, registerNumber, studentName, routeNumber, boardingStop, validityDate, amountPaid);
    }
}
