
package br.com.codicis.domain.model;

import br.com.codicis.domain.enums.AnalysisStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Analysis} domain aggregate.
 *
 * <p>Verifies analysis initialization, successful completion,
 * failure transitions, and lifecycle validation.</p>
 */
class AnalysisTest {

    @Test
    void shouldStartAnalysis() {
        Instant now = Instant.now();

        Analysis analysis = Analysis.start(
                UUID.randomUUID(),
                "codicis-project",
                "CustomerService.java",
                now
        );

        assertEquals(AnalysisStatus.RUNNING, analysis.getStatus());
        assertEquals("codicis-project", analysis.getProjectKey());
        assertTrue(analysis.getIssues().isEmpty());
        assertTrue(analysis.getMetrics().isEmpty());
        assertNull(analysis.getFinishedAt());
    }

    @Test
    void shouldCompleteAnalysis() {
        Instant startedAt = Instant.parse("2026-12-19T10:00:00Z");
        Instant finishedAt = Instant.parse("2026-12-19T10:05:00Z");

        Analysis running = Analysis.start(
                UUID.randomUUID(),
                "codicis-project",
                "CustomerService.java",
                startedAt
        );

        Analysis completed = running.complete(
                List.of(),
                List.of(),
                finishedAt
        );

        assertEquals(AnalysisStatus.RUNNING, running.getStatus());
        assertEquals(AnalysisStatus.COMPLETED, completed.getStatus());
        assertEquals(finishedAt, completed.getFinishedAt());
    }

    @Test
    void shouldRejectCompletionWhenAnalysisIsNotRunning() {
        Instant now = Instant.now();

        Analysis running = Analysis.start(
                UUID.randomUUID(),
                "codicis-project",
                "CustomerService.java",
                now
        );

        Analysis completed = running.complete(
                List.of(),
                List.of(),
                now.plusSeconds(60)
        );

        assertThrows(
                IllegalStateException.class,
                () -> completed.complete(
                        List.of(),
                        List.of(),
                        now.plusSeconds(120)
                )
        );
    }

    @Test
    void shouldRejectFinishedTimeBeforeStartedTime() {
        Instant startedAt = Instant.parse("2026-12-19T10:00:00Z");
        Instant finishedAt = Instant.parse("2026-12-19T09:00:00Z");

        Analysis analysis = Analysis.start(
                UUID.randomUUID(),
                "codicis-project",
                "CustomerService.java",
                startedAt
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> analysis.complete(
                        List.of(),
                        List.of(),
                        finishedAt
                )
        );
    }

    @Test
    void shouldFailAnalysis() {
        Instant startedAt = Instant.now();

        Analysis running = Analysis.start(
                UUID.randomUUID(),
                "codicis-project",
                "CustomerService.java",
                startedAt
        );

        Analysis failed = running.fail(startedAt.plusSeconds(30));

        assertEquals(AnalysisStatus.RUNNING, running.getStatus());
        assertEquals(AnalysisStatus.FAILED, failed.getStatus());
        assertNotNull(failed.getFinishedAt());
    }

}