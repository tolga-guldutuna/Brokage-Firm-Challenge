# Brokerage Firm Challenge instructions

- Use Java 25 and the managed Spring Boot dependencies. Run `mvn clean verify`.
- Preserve the HTTP context, order states, and BigDecimal monetary arithmetic. Test each order state transition when changing service logic.
- Keep credentials in environment variables. Test against embedded H2 or a disposable database. Never connect tests to an existing PostgreSQL instance.
- Keep generated files out of commits. Report actual test results and compatibility limits.
- The `customer` account may only list orders of the customer set in `BROKERAGE_CUSTOMER_UID`; when unset it is denied. Everything else is admin-only. Extend `SecurityBoundaryTest` before opening another endpoint to customers.
