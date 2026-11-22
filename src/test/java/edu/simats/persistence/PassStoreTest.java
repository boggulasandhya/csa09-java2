package edu.simats.persistence;

import edu.simats.persistence.filestore.PassStore;
import edu.simats.persistence.model.BusPass;
import edu.simats.persistence.util.SampleDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PassStoreTest {

    @TempDir
    Path tempDir;

    private File dataFile;
    private PassStore store;

    @BeforeEach
    public void setup() throws IOException {
        dataFile = tempDir.resolve("test_passes.txt").toFile();
        SampleDataGenerator.generateAdversarialFile(dataFile);
        store = new PassStore(dataFile);
    }

    @Test
    public void testFindExistingValidRecord() {
        BusPass pass = store.find("P1003");
        assertNotNull(pass, "P1003 record should be found");
        assertEquals("P1003", pass.getPassId());
        assertEquals("Kavya Sundaram", pass.getStudentName());
        assertEquals(104, pass.getRouteNumber());
    }

    @Test
    public void testFindDamagedRecordReturnsNull() {
        // P1002 is a damaged line with missing fields
        BusPass pass = store.find("P1002");
        assertNull(pass, "Searching for damaged record P1002 must return null per assignment spec");
    }

    @Test
    public void testFindNonExistentRecordReturnsNull() {
        BusPass pass = store.find("P9999");
        assertNull(pass, "Searching for non-existent record must return null");
    }

    @Test
    public void testAddAndListRoute() {
        BusPass newPass = new BusPass("P2001", "RA2411003019999", "Test Student", 104, "Tambaram", LocalDate.now().plusMonths(3), 18500.0);
        store.add(newPass);

        BusPass retrieved = store.find("P2001");
        assertNotNull(retrieved);
        assertEquals("Test Student", retrieved.getStudentName());

        List<BusPass> route104 = store.list(104);
        assertTrue(route104.size() >= 3, "Route 104 should contain multiple valid passes");
    }
}
