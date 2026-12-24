package group.esploro.regulus.adk.spring;

import group.esploro.regulus.observability.audit.AuditLimits;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class RequestCorrelationId {

    private static final Pattern REQUEST_ID =
            Pattern.compile("[A-Za-z0-9._-]+");

    private static final Pattern TRACEPARENT =
            Pattern.compile("00-([0-9a-f]{32})-([0-9a-f]{16})-[0-9a-f]{2}");

    private RequestCorrelationId() {
    }

    static String resolve(String requestId, String traceparent) {

        if (requestId != null
                && requestId.length() <= AuditLimits.CORRELATION_ID
                && REQUEST_ID.matcher(requestId).matches()) {

            return requestId;
        }

        if (traceparent != null && traceparent.length() == 55) {

            Matcher matcher = TRACEPARENT.matcher(traceparent);

            if (matcher.matches()) {

                String traceId = matcher.group(1);
                String parentId = matcher.group(2);

                if (!traceId.equals("0".repeat(32))
                        && !parentId.equals("0".repeat(16))) {

                    return traceId;
                }
            }
        }

        return UUID.randomUUID().toString();
    }
}
