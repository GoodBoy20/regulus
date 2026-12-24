package group.esploro.regulus.adk.spring;

import org.junit.jupiter.api.Test;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RequestCorrelationIdTest {

    private static final String TRACE_ID =
            "4bf92f3577b34da6a3ce929d0e0e4736";

    private static final String TRACEPARENT =
            "00-" + TRACE_ID + "-00f067aa0ba902b7-01";

    @Test
    void preservesValidRequestId() {
        assertThat(RequestCorrelationId.resolve("abc123", null))
                .isEqualTo("abc123");
    }

    @Test
    void prefersRequestIdOverTraceparent() {
        assertThat(RequestCorrelationId.resolve("abc123", TRACEPARENT))
                .isEqualTo("abc123");
    }

    @Test
    void extractsValidTraceId() {
        assertThat(RequestCorrelationId.resolve(null, TRACEPARENT))
                .isEqualTo(TRACE_ID);
    }

    @Test
    void generatesIdWhenHeadersAreMissing() {
        assertUuid(RequestCorrelationId.resolve(null, null));
    }

    @Test
    void rejectsUnsafeCharacters() {
        assertUuid(RequestCorrelationId.resolve("abc\r\n123", null));
    }

    @Test
    void rejectsOverlongRequestId() {
        assertUuid(RequestCorrelationId.resolve("a".repeat(37), null));
    }

    @Test
    void acceptsMaximumLengthRequestId() {
        String id = "a".repeat(36);

        assertThat(RequestCorrelationId.resolve(id, null))
                .isEqualTo(id);
    }

    @Test
    void rejectsMalformedTraceparent() {
        assertUuid(RequestCorrelationId.resolve(null, "invalid-trace"));
    }

    @Test
    void rejectsAllZeroTraceId() {
        String invalid = "00-" + "0".repeat(32)
                + "-00f067aa0ba902b7-01";

        assertUuid(RequestCorrelationId.resolve(null, invalid));
    }

    @Test
    void rejectsAllZeroParentId() {
        String invalid = "00-" + TRACE_ID + "-" + "0".repeat(16) + "-01";

        assertUuid(RequestCorrelationId.resolve(null, invalid));
    }

    private static void assertUuid(String value) {
        assertThat(UUID.fromString(value).toString())
                .isEqualTo(value);
    }
}
