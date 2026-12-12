# Security and account model

- Public registration accepts email, password, and display name. It always assigns `STUDENT`; clients cannot submit a role.
- Emails are normalized to lowercase and uniquely constrained in PostgreSQL.
- Passwords are hashed with BCrypt (work factor 12). Passwords must be at least 12 characters and are capped at BCrypt's 72-byte input limit.
- Login issues a cryptographically random opaque bearer token that expires after 12 hours. The database stores only its SHA-256 digest, never the raw token.
- Login and registration have application-level, process-local throttles: 5 failed logins/15 minutes per normalized email, 20/15 minutes per client IP, and 5 registrations/hour per IP by default. Limits are configurable with environment-backed properties. `429` responses include `Retry-After` and a generic detail. The counters reset on restart and are not shared across instances; edge rate limiting remains recommended.
- Client IP resolution ignores `X-Forwarded-For` unless the immediate socket peer is explicitly listed in `APP_SECURITY_TRUSTED_PROXY_IPS` as a comma-separated set of exact IP addresses. Forwarded headers must be overwritten by that trusted proxy. `server.forward-headers-strategy` is disabled so an untrusted forwarded header cannot change the socket peer used by throttling.
- Logout revokes only the current authenticated session. Each API request verifies the token against an unexpired, unrevoked session.
- Spring Security is stateless. CSRF is disabled because authentication uses an explicit Authorization bearer header rather than ambient browser cookies.
- API responses deny framing and use a `no-referrer` policy. In production behind a TLS-terminating proxy, configure HSTS at that proxy; the API does not trust forwarded headers for secure-request detection.
- Only sanitized health and build-info actuator endpoints are public. API routes require authentication; admin routes additionally require the `ADMIN` role.
- Profile routes are scoped to the authenticated user. Password hashes, tokens, and internal error details are never included in API responses.
- The `ADMIN` role is reserved for trusted provisioning. There is no public role-promotion endpoint; do not promote accounts through an untrusted client.

## Remaining security work before public launch

- Add scheduled cleanup for expired/revoked sessions, password change, account deletion and export, and trusted one-time admin provisioning (Phase 22 in progress).
- Add email verification/account recovery and complete a deployment-specific security review.
- Run a deployment-specific security review, confirm proxy/header behavior, database network isolation, backups, and secret rotation.

Do not treat this checklist as a substitute for a security assessment. See [deployment.md](deployment.md) for launch operations.
