package group.esploro.regulus.observability.audit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuditRequestCorrelationTest {

    private final AuditLogger logger = new AuditLogger();
    private final List<AuditEvent> events = new ArrayList<>();

    @AfterEach
    void clearMdc() {
        MDC.remove(AuditLogger.MDC_CORRELATION_ID);
    }

    @Test
    void fillsMissingCorrelationId() {

        MDC.put(AuditLogger.MDC_CORRELATION_ID, "request-123");
        logger.addSink(events::add);

        logger.log(AuditEvent.builder()
                .type(AuditEvent.EventType.DATA_ACCESS)
                .build());

        assertThat(events).hasSize(1);
        assertThat(events.getFirst().correlationId())
                .isEqualTo("request-123");

        assertThat(events.getFirst().metadata())
                .containsEntry("request_correlation_id", "request-123");
    }

    @Test
    void preservesExistingCorrelationId() {

        MDC.put(AuditLogger.MDC_CORRELATION_ID, "request-456");
        logger.addSink(events::add);

        logger.log(AuditEvent.builder()
                .type(AuditEvent.EventType.DATA_ACCESS)
                .correlationId("invocation-123")
                .build());

        assertThat(events).hasSize(1);

        assertThat(events.getFirst().correlationId())
                .isEqualTo("invocation-123");

        assertThat(events.getFirst().metadata())
                .containsEntry("request_correlation_id", "request-456");
    }

    @Test
    void preservesBehaviourWithoutRequestContext() {

        logger.addSink(events::add);

        AuditEvent event = AuditEvent.builder()
                .type(AuditEvent.EventType.DATA_ACCESS)
                .correlationId("existing-123")
                .build();

        logger.log(event);

        assertThat(events).hasSize(1);
        assertThat(events.getFirst()).isSameAs(event);

        assertThat(events.getFirst().metadata())
                .doesNotContainKey("request_correlation_id");
    }
}
