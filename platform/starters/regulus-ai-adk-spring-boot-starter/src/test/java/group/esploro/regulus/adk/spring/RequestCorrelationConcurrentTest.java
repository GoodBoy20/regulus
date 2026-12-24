package group.esploro.regulus.adk.spring;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class RequestCorrelationConcurrentTest {

    @Test
    void isolatesCorrelationIdsAcrossConcurrentRequests() throws Exception {
        RequestCorrelationFilter filter = new RequestCorrelationFilter();
        CyclicBarrier barrier = new CyclicBarrier(2);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<String> first = executor.submit(
                () -> executeRequest(filter, barrier, "request-001"));

            Future<String> second = executor.submit(
                () -> executeRequest(filter, barrier, "request-002"));

            assertThat(first.get(10, TimeUnit.SECONDS))
                .isEqualTo("request-001");

            assertThat(second.get(10, TimeUnit.SECONDS))
                .isEqualTo("request-002");
        }
    }

    private String executeRequest(
            RequestCorrelationFilter filter,
            CyclicBarrier barrier,
            String requestId) throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Request-Id", requestId);

        try {
            filter.doFilter(request, response, (req, res) -> {
                try {
                    barrier.await(5, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new ServletException(e);
                }

                assertThat(MDC.get("correlationId"))
                    .isEqualTo(requestId);
            });

            assertThat(MDC.get("correlationId")).isNull();

            return response.getHeader("X-Request-Id");
        } finally {
            MDC.remove("correlationId");
        }
    }
}
