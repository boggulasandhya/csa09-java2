import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain entity representing a university bus pass.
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

    public BusPass() {}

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

    public String getPassId() { return passId; }
    public String getRegisterNumber() { return registerNumber; }
    public String getStudentName() { return studentName; }
    public int getRouteNumber() { return routeNumber; }
    public String getBoardingStop() { return boardingStop; }
    public LocalDate getValidityDate() { return validityDate; }
    public double getAmountPaid() { return amountPaid; }

    public String toDelimitedString() {
        return String.format("%s,%s,%s,%d,%s,%s,%.2f",
                passId, registerNumber, studentName, routeNumber, boardingStop, validityDate, amountPaid);
    }

    public static BusPass fromDelimitedString(String line) {
        if (line == null || line.trim().isEmpty()) {
            throw new IllegalArgumentException("Cannot parse empty line");
        }
        String[] parts = line.split(",", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Invalid field count: expected 7, found " + parts.length);
        }
        return new BusPass(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                Integer.parseInt(parts[3].trim()),
                parts[4].trim(),
                LocalDate.parse(parts[5].trim()),
                Double.parseDouble(parts[6].trim())
        );
    }

    @Override
    public String toString() {
        return String.format("BusPass[ID=%s, RegNo=%s, Name='%s', Route=%d, Stop='%s', ValidUntil=%s, Amount=₹%.2f]",
                passId, registerNumber, studentName, routeNumber, boardingStop, validityDate, amountPaid);
    }
}
