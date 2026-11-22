package edu.simats.persistence;

import edu.simats.persistence.service.SafeLoginService;
import edu.simats.persistence.service.UnsafeLoginService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SecurityTest {

    @Test
    public void testSqlInjectionBypassesUnsafeLogin() {
        UnsafeLoginService unsafe = new UnsafeLoginService();
        String payload = "' OR '1'='1";
        boolean bypass = unsafe.authenticate(payload, "invalid_password");
        assertTrue(bypass, "Unsafe SQL string concatenation must be vulnerable to ' OR '1'='1 bypass");
    }

    @Test
    public void testSqlInjectionBlockedByPreparedStatement() {
        SafeLoginService safe = new SafeLoginService();
        String payload = "' OR '1'='1";
        boolean bypass = safe.authenticate(payload, "invalid_password");
        assertFalse(bypass, "PreparedStatement must treat injection as literal data and reject access");
    }
}
