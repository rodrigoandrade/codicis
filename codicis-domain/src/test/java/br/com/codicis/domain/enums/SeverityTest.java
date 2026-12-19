
package br.com.codicis.domain.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for severity priority comparison.
 *
 * <p>Verifies the priority ordering and comparison behavior
 * of the {@link Severity} enumeration.</p>
 */
class SeverityTest {

    @Test
    void shouldCompareSeverityPriority() {
        assertTrue(Severity.BLOCKER.isHigherThan(Severity.CRITICAL));
        assertTrue(Severity.CRITICAL.isHigherThan(Severity.MAJOR));
        assertTrue(Severity.MAJOR.isHigherThan(Severity.MINOR));
        assertTrue(Severity.MINOR.isHigherThan(Severity.INFO));
    }

    @Test
    void shouldReturnFalseForLowerPriority() {
        assertFalse(Severity.INFO.isHigherThan(Severity.BLOCKER));
    }

}