# Storely Ktor security review

This note records the security boundary found during the README and source review. It is intentionally conservative: the API must not be treated as production-ready while the open items below remain.

## Addressed in the current pull request

- New registrations hash passwords with BCrypt and force the role to `user`.
- Login verifies BCrypt hashes before issuing a JWT.
- Existing legacy plaintext-password records are upgraded to BCrypt after a successful login.
- User administration under `/users` requires a valid JWT and the `admin` role.
- User API responses use a public DTO and do not serialize password hashes.
- Database connection settings and JWT signing key are provided at runtime, not hard-coded in application source.
- Tests cover registration hashing, wrong-password rejection, role escalation prevention, authenticated admin access and password-hash redaction.

## High-priority open items

The route implementations for the following resource groups still accept user IDs or resource IDs from request paths/bodies without consistently verifying ownership against the authenticated identity:

- `/basket` — reads and mutates baskets using caller-supplied user IDs.
- `/fav` — reads and mutates favourites without a verified owner check.
- `/orders` — reads and mutates orders using caller-supplied user/order IDs.
- `/products` — public catalogue reads may be intentional, but product mutations need admin authorization.
- Payment, category and delivery routes require a separate endpoint-by-endpoint authorization review.

The Android repository's current Retrofit API client does not yet show a bearer-token interceptor, and several service interfaces are incomplete. Protecting the commerce endpoints must be coordinated with the client rather than done by blindly wrapping every route.

## Required before public/production use

1. Add a stable user ID claim to JWTs and derive the caller identity from the verified token.
2. Enforce owner-only access for baskets, favourites and orders; never trust a user ID supplied by the request as proof of ownership.
3. Restrict product, category, delivery and payment administration to authorized staff/admin roles.
4. Add a Retrofit bearer-token interceptor and refresh/logout handling in the Android client.
5. Add integration tests for unauthenticated denial, owner isolation, cross-user access denial and admin-only operations.
6. Rotate the JWT signing key that was committed in earlier repository history. Removing it from the current branch does not invalidate previously exposed copies.
7. Confirm whether any existing database contains plaintext passwords. The new login flow upgrades a legacy record on successful authentication; accounts that cannot log in should go through a password-reset/re-registration process.

No hosted database, deployment, provider credential or production secret was changed during this review.
