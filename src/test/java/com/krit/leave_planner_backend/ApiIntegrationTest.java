package com.krit.leave_planner_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Real HTTP calls against the running app with a real MySQL (needs Docker). */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "jwt.secret=integration-test-secret-longer-than-32-characters")
@Import(ApiIntegrationTest.MySqlConfig.class)
class ApiIntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class MySqlConfig {
        @Bean
        @ServiceConnection
        MySQLContainer mysqlContainer() {
            return new MySQLContainer(DockerImageName.parse("mysql:8.4"));
        }
    }

    private static final String MANAGER = "manager@demo.com";   // id 1
    private static final String USER = "user@demo.com";         // id 2
    private static final String PASSWORD = "Demo@123";

    @LocalServerPort
    int port;

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void guestsCanReadButNeverSeePrivateFields() throws Exception {
        HttpResponse<String> users = call("GET", "/api/users", null, null);

        assertThat(users.statusCode()).isEqualTo(200);
        assertThat(users.body()).contains("Meera Joshi").doesNotContain("password", "email", "$2a$");
        assertThat(call("GET", "/api/holidays?startDate=2027-01-01&endDate=2027-12-31", null, null).body())
                .contains("2027-01-26", "Republic Day");
    }

    @Test
    void guestsCannotWrite() throws Exception {
        assertThat(call("PUT", "/api/leaves", null, leave(2, "2028-01-03", "2028-01-03", "P")).statusCode()).isEqualTo(401);
        assertThat(call("DELETE", "/api/leaves?userId=2&startDate=2028-01-03&endDate=2028-01-03", null, null).statusCode()).isEqualTo(401);
    }

    @Test
    void wrongPasswordIs401AndBadTokenStillAllowsPublicPages() throws Exception {
        String body = "{\"email\":\"%s\",\"password\":\"wrong\"}".formatted(USER);

        assertThat(call("POST", "/api/auth/login", null, body).statusCode()).isEqualTo(401);
        assertThat(call("POST", "/api/auth/login", null, "{}").statusCode()).isEqualTo(400);
        assertThat(call("GET", "/api/users", "not-a-real-token", null).statusCode()).isEqualTo(200);
        assertThat(call("PUT", "/api/leaves", "not-a-real-token", leave(2, "2028-01-03", "2028-01-03", "P")).statusCode())
                .isEqualTo(401);
    }

    @Test
    void userCanSetChangeAndRemoveOwnLeave() throws Exception {
        String token = logIn(USER);
        String range = "startDate=2028-01-06&endDate=2028-01-10";   // Thursday to Monday

        HttpResponse<String> saved = call("PUT", "/api/leaves", token, leave(2, "2028-01-06", "2028-01-10", "P"));
        assertThat(saved.statusCode()).isEqualTo(200);
        assertThat(saved.body()).contains("2028-01-06", "2028-01-07", "2028-01-10")
                .doesNotContain("2028-01-08", "2028-01-09");

        // Changing one day in the middle leaves the others alone
        assertThat(call("PUT", "/api/leaves", token, leave(2, "2028-01-07", "2028-01-07", "1HF")).statusCode())
                .isEqualTo(200);
        assertThat(call("GET", "/api/leaves?" + range, null, null).body()).isEqualTo("["
                + "{\"userId\":2,\"leaveDate\":\"2028-01-06\",\"type\":\"P\"},"
                + "{\"userId\":2,\"leaveDate\":\"2028-01-07\",\"type\":\"1HF\"},"
                + "{\"userId\":2,\"leaveDate\":\"2028-01-10\",\"type\":\"P\"}]");

        assertThat(call("DELETE", "/api/leaves?userId=2&" + range, token, null).statusCode()).isEqualTo(204);
        assertThat(call("GET", "/api/leaves?" + range, null, null).body()).isEqualTo("[]");
    }

    @Test
    void onlyManagersCanEditOthers() throws Exception {
        String body = leave(3, "2028-01-05", "2028-01-05", "P");

        assertThat(call("PUT", "/api/leaves", logIn(USER), body).statusCode()).isEqualTo(403);
        assertThat(call("PUT", "/api/leaves", logIn(MANAGER), body).statusCode()).isEqualTo(200);
    }

    @Test
    void badInputIs400NotFoundIs404() throws Exception {
        String token = logIn(MANAGER);

        assertThat(call("GET", "/api/leaves?startDate=2026-51-01&endDate=2026-51-31", null, null).statusCode())
                .isEqualTo(400);
        assertThat(call("PUT", "/api/leaves", token, leave(1, "2028-01-03", "2028-01-03", "XX")).statusCode()).isEqualTo(400);
        assertThat(call("PUT", "/api/leaves", token, leave(1, "2028-01-01", "2028-01-01", "P")).statusCode()).isEqualTo(400); // Saturday
        assertThat(call("PUT", "/api/leaves", token, leave(999, "2028-01-03", "2028-01-03", "P")).statusCode()).isEqualTo(404);
    }

    private String logIn(String email) throws Exception {
        String body = "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD);
        HttpResponse<String> response = call("POST", "/api/auth/login", null, body);
        assertThat(response.statusCode()).isEqualTo(200);

        Matcher token = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(response.body());
        assertThat(token.find()).isTrue();
        return token.group(1);
    }

    private static String leave(int userId, String startDate, String endDate, String type) {
        return "{\"userId\":%d,\"startDate\":\"%s\",\"endDate\":\"%s\",\"type\":\"%s\"}"
                .formatted(userId, startDate, endDate, type);
    }

    private HttpResponse<String> call(String method, String path, String token, String body)
            throws IOException, InterruptedException {

        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
