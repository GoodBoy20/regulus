# Observability

## Request correlation IDs

The ADK Spring Boot starter automatically registers a request correlation
filter in servlet-based applications.

The filter selects a correlation ID in the following order:

1. A valid `X-Request-Id` header.
2. The trace ID from a valid version `00` W3C `traceparent` header.
3. A newly generated UUID.

Request IDs must contain no more than 36 characters and use only ASCII
letters, digits, dots, underscores or hyphens. Invalid headers are ignored.

The selected ID is available in the MDC as `correlationId` and returned
in the `X-Request-Id` response header.

The governance interceptor reuses an existing correlation ID.
Audit events recorded within the request MDC context include
`request_correlation_id` metadata without replacing existing invocation IDs.

The filter cleans up the request MDC context in a finally block.
MDC is thread-local and does not automatically propagate to arbitrary
background threads.

## Example

Run against a running application using the ADK Spring Boot starter:

```bash
curl -i -H "X-Request-Id: abc123" http://localhost:8080/actuator/health
```

The response includes the header `X-Request-Id: abc123`.
