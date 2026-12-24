package group.esploro.regulus.adk.spring;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

final class RequestCorrelationFilter extends OncePerRequestFilter {

    static final String MDC_KEY = "correlationId";
    static final String REQUEST_ID_HEADER = "X-Request-Id";

    private static final String REQUEST_ATTRIBUTE =
            RequestCorrelationFilter.class.getName() + ".correlationId";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String correlationId =
                (String) request.getAttribute(REQUEST_ATTRIBUTE);

        if (correlationId == null) {

            correlationId = RequestCorrelationId.resolve(
                    request.getHeader(REQUEST_ID_HEADER),
                    request.getHeader("traceparent"));

            request.setAttribute(REQUEST_ATTRIBUTE, correlationId);
        }

        String previousId = MDC.get(MDC_KEY);

        MDC.put(MDC_KEY, correlationId);

        try {

            response.setHeader(REQUEST_ID_HEADER, correlationId);

            filterChain.doFilter(request, response);

        } finally {

            MDC.remove(MDC_KEY);

            if (previousId != null) {
                MDC.put(MDC_KEY, previousId);
            }
        }
    }

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }
}
