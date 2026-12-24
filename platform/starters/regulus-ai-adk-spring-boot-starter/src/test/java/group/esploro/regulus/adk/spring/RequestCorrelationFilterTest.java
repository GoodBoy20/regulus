package group.esploro.regulus.adk.spring;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestCorrelationFilterTest {

    private final RequestCorrelationFilter filter =
            new RequestCorrelationFilter();

    @AfterEach
    void clearMdc() {
        MDC.remove("correlationId");
    }

    @Test
    void preservesIncomingRequestId() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Request-Id", "abc123");

        filter.doFilter(request, response, (req, res) -> {
            assertThat(MDC.get("correlationId"))
                    .isEqualTo("abc123");
        });

        assertThat(response.getHeader("X-Request-Id"))
                .isEqualTo("abc123");

        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    void generatesIdWhenHeaderIsMissing() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
            String id = MDC.get("correlationId");

            assertThat(UUID.fromString(id).toString()).isEqualTo(id);
            assertThat(response.getHeader("X-Request-Id")).isEqualTo(id);
        });

        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    void clearsMdcWhenExceptionOccurs() {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Request-Id", "error-request");

        assertThatThrownBy(() ->
                filter.doFilter(request, response, (req, res) -> {
                    throw new ServletException("Test exception");
                }))
                .isInstanceOf(ServletException.class);

        assertThat(MDC.get("correlationId")).isNull();
    }

    @Test
    void restoresPreviousMdcValue() throws Exception {

        MDC.put("correlationId", "previous-id");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Request-Id", "new-id");

        filter.doFilter(request, response, (req, res) -> {
            assertThat(MDC.get("correlationId")).isEqualTo("new-id");
        });

        assertThat(MDC.get("correlationId")).isEqualTo("previous-id");
    }

    @Test
    void rejectsUnsafeRequestId() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Request-Id", "invalid request!");

        filter.doFilter(request, response, (req, res) -> {
            String id = MDC.get("correlationId");
            assertThat(UUID.fromString(id).toString()).isEqualTo(id);
        });

        assertThat(response.getHeader("X-Request-Id"))
                .isNotEqualTo("invalid request!");
    }

    @Test
    void reusesIdDuringAsyncDispatch() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        String originalId = response.getHeader("X-Request-Id");

        request.setDispatcherType(DispatcherType.ASYNC);

        filter.doFilter(request, response, (req, res) -> {
            assertThat(MDC.get("correlationId")).isEqualTo(originalId);
        });

        assertThat(MDC.get("correlationId")).isNull();
    }
}
