package com.brokenFirmChallenge.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:security-boundary;DB_CLOSE_DELAY=-1",
        "BROKERAGE_ADMIN_PASSWORD=test-admin-only",
        "BROKERAGE_CUSTOMER_PASSWORD=test-customer-only",
        "BROKERAGE_CUSTOMER_UID=" + SecurityBoundaryTest.OWN_UID
})
class SecurityBoundaryTest {
    static final String OWN_UID = "22222222-2222-2222-2222-222222222222";
    static final String OTHER_UID = "33333333-3333-3333-3333-333333333333";

    @Value("${local.server.port}")
    private int port;

    @Test
    void customerListsOwnOrders() throws Exception {
        for (HttpResponse<String> response : new HttpResponse[]{
                byStatus("customer", OWN_UID), byDate("customer", OWN_UID)}) {
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains(OWN_UID).doesNotContain(OTHER_UID);
        }
    }

    @Test
    void customerCannotListAnotherCustomersOrders() throws Exception {
        for (HttpResponse<String> response : new HttpResponse[]{
                byStatus("customer", OTHER_UID), byDate("customer", OTHER_UID),
                send("customer", "POST", "/orders/list-by-status", "{\"status\":\"PENDING\"}")}) {
            assertThat(response.statusCode()).isEqualTo(403);
            assertThat(response.body()).doesNotContain("AAPL");
        }
    }

    @ParameterizedTest
    @CsvSource({
            "GET,/orders/all", "POST,/orders/create", "POST,/orders/cancel", "POST,/orders/match",
            "GET,/customers/all", "POST,/customers/get-by-uid", "POST,/customers/deposit", "POST,/customers/withdraw",
            "GET,/assets/all", "POST,/assets/list", "POST,/processes/assets/list",
            "PUT,/processes/customers/change-password", "GET,/employees/all"
    })
    void customerCannotReachAdministrativeEndpoints(String method, String path) throws Exception {
        assertThat(send("customer", method, path, "{}").statusCode()).isEqualTo(403);
    }

    @Test
    void adminListsAnyCustomersOrders() throws Exception {
        HttpResponse<String> response = byStatus("admin", OTHER_UID);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains(OTHER_UID);
        assertThat(send("admin", "GET", "/orders/all", "").statusCode()).isEqualTo(200);
    }

    @Test
    void anonymousRequestsAreRejected() throws Exception {
        assertThat(byStatus(null, OWN_UID).statusCode()).isIn(302, 401);
    }

    private HttpResponse<String> byStatus(String user, String uid) throws Exception {
        return send(user, "POST", "/orders/list-by-status",
                "{\"customerUid\":\"" + uid + "\",\"status\":\"PENDING\"}");
    }

    private HttpResponse<String> byDate(String user, String uid) throws Exception {
        return send(user, "POST", "/orders/list", "{\"customerUid\":\"" + uid
                + "\",\"startDate\":\"2024-01-01T00:00:00\",\"endDate\":\"2025-01-01T00:00:00\"}");
    }

    private HttpResponse<String> send(String user, String method, String path, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + port + "/Brokage-Firm-Challenge" + path))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body));
        if (user != null) {
            String credentials = user + ":test-" + user + "-only";
            request.header("Authorization", "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes()));
        }
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
