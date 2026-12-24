package com.project.red.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.project.red.TestcontainersConfiguration;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
final class ProblemDetailAuthenticationEntryPointTest {
  @LocalServerPort int port;
  @Autowired ObjectMapper mapper;

  @Nested
  final class Commence {
    @Test
    void protectedPath_isForbiddenAsProblemJson() throws Exception {
      var response = get("/api/users");

      assertAll(
          () -> assertThat(response.status()).isEqualTo(403),
          () -> assertThat(response.contentType()).isEqualTo("application/problem+json"),
          () -> assertThat(response.body().path("title").asString()).isEqualTo("Forbidden"),
          () -> assertThat(response.body().path("status").asInt()).isEqualTo(403),
          () -> assertThat(response.body().path("instance").asString()).isEqualTo("/api/users"),
          () -> assertThat(response.body().has("type")).isFalse());
    }

    @Test
    void protectedActuatorEndpoint_isForbiddenAsProblemJson() throws Exception {
      var response = get("/actuator/metrics");

      assertAll(
          () -> assertThat(response.status()).isEqualTo(403),
          () -> assertThat(response.contentType()).isEqualTo("application/problem+json"),
          () ->
              assertThat(response.body().path("instance").asString())
                  .isEqualTo("/actuator/metrics"));
    }
  }

  private record Response(int status, String contentType, JsonNode body) {}

  private Response get(String path) throws Exception {
    var response =
        HttpClient.newHttpClient()
            .send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                HttpResponse.BodyHandlers.ofString());

    return new Response(
        response.statusCode(),
        response.headers().firstValue("Content-Type").orElseThrow(),
        mapper.readTree(response.body()));
  }
}
