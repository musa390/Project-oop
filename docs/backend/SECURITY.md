# Security

The target production controls are BCrypt password hashing, JWT rotation, secure HTTPS cookies, CORS allowlists, validation, least-privilege database credentials, sanitized errors, rate limiting, security headers, and audit logging. Secrets belong in local `.env`, hosting variables, or CI secrets only.

Current limitation: production authentication, CORS, CSRF, and rate limiting are not verified because the Member 2 security module and deployment environment are absent.
