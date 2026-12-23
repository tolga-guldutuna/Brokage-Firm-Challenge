# Brokerage Firm Challenge

Spring Boot demonstration for customer, asset and order management. It supports listing, creating, cancelling and matching orders, along with customer balance and asset operations. The repo name and HTTP context preserve the historical spelling.

## Local setup

Requires Java 25 and Maven or the included Maven Wrapper.

```powershell
$env:BROKERAGE_ADMIN_PASSWORD = '<choose-a-local-password>'
$env:BROKERAGE_CUSTOMER_PASSWORD = '<choose-a-different-local-password>'
.\mvnw.cmd spring-boot:run
```

Use `./mvnw` on Linux or macOS after exporting the same variables. Open the [local Swagger UI](http://localhost:8585/Brokage-Firm-Challenge/swagger-ui/index.html). The [Postman collection](Brokage%20Firm%20Challenge%20API.postman_collection.json) provides request examples.

The default embedded H2 database initializes demo records and resets when the process stops. Use only synthetic data. External PostgreSQL deployments must set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`, and prepare the schema separately. External databases do not run the demo initialization by default.

## API map

| Paths within the context | Purpose |
|---|---|
| `/orders` | List, create, match and cancel orders |
| `/customers`, `/processes/customers` | Customer lookup, funds and account operations |
| `/assets`, `/processes/assets` | Asset queries and updates |
| `/employees` | Employee accounts |

## Build and verify

```bash
./mvnw clean verify
```

The suite checks embedded schema/fixtures and order DTO mapping. A packaged JAR can run using `java -jar target/Brokage-Firm-Challenge-v0.0.1.jar`. [GitHub Actions](https://github.com/tolga-guldutuna/Brokage-Firm-Challenge/actions)

This challenge application uses static role accounts. Review authorization and replace any historical database credentials before deploying with external access. Repository history is subject to the project's normal retention policy.
