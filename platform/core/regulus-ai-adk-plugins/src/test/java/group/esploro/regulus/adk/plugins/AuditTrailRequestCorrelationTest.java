package group.esploro.regulus.adk.plugins;

import group.esploro.regulus.observability.audit.AuditEvent;
import group.esploro.regulus.observability.audit.AuditLogger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AuditTrailRequestCorrelationTest {

    @AfterEach
    void clearMdc() {
        MDC.remove(AuditLogger.MDC_CORRELATION_ID);
    }

    @Test
    void recordsRequestIdWithoutReplacingInvocationId() {

        MDC.put(AuditLogger.MDC_CORRELATION_ID, "request-123");

        AuditTrail trail = new AuditTrail(event -> { });

        CallContext context = CallContext.builder()
                .invocationId("invocation-456")
                .build();

        var sealed = trail.recordAction(
                context,
                AuditEvent.EventType.AGENT_INVOCATION,
                "agent.start",
                "test-agent",
                AuditEvent.Outcome.SUCCESS,
                null,
                Map.of());

        assertThat(sealed.event().correlationId())
                .isEqualTo("invocation-456");

        assertThat(sealed.event().metadata())
                .containsEntry("request_correlation_id", "request-123");
    }

    @Test
    void correlatedAuditEventsStillVerify() {

        MDC.put(AuditLogger.MDC_CORRELATION_ID, "request-789");

        AuditTrail trail = new AuditTrail(event -> { });

        var first = trail.record(AuditEvent.builder()
                .type(AuditEvent.EventType.DATA_ACCESS)
                .correlationId("invocation-1")
                .build());

        var second = trail.record(AuditEvent.builder()
                .type(AuditEvent.EventType.DATA_ACCESS)
                .correlationId("invocation-2")
                .build());

        assertThat(trail.verify(List.of(first, second))).isTrue();
    }

    @Test
    void preservesAuditBehaviourWithoutRequestContext() {

        AuditTrail trail = new AuditTrail(event -> { });

        var sealed = trail.record(AuditEvent.builder()
                .type(AuditEvent.EventType.DATA_ACCESS)
                .correlationId("invocation-123")
                .build());

        assertThat(sealed.event().correlationId())
                .isEqualTo("invocation-123");

        assertThat(sealed.event().metadata())
                .doesNotContainKey("request_correlation_id");
    }
}
