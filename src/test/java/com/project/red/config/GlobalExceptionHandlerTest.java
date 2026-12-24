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
final class GlobalExceptionHandlerTest {
  private static final String TYPE_BASE = "https://project-red.com/problems/";

  @LocalServerPort int port;
  @Autowired ObjectMapper mapper;

  @Nested
  final class SignUp {
    @Test
    void duplicateEmail_isConflict() throws Exception {
      post("{\"email\":\"taken@test.com\",\"password\":\"abcd1234\",\"nickname\":\"first\"}");

      var response =
          post("{\"email\":\"taken@test.com\",\"password\":\"abcd1234\",\"nickname\":\"second\"}");

      assertAll(
          () -> assertThat(response.status()).isEqualTo(409),
          () ->
              assertThat(response.body().path("type").asString())
                  .isEqualTo(TYPE_BASE + "email-duplicated"),
          () -> assertThat(response.body().path("title").asString()).isEqualTo("Email Duplicated"),
          () ->
              assertThat(response.body().path("detail").asString())
                  .isEqualTo("that email address is already in use"));
    }

    @Test
    void missingFields_reportEveryInvalidFieldInOrder() throws Exception {
      var response = post("{}");

      assertAll(
          () -> assertThat(response.status()).isEqualTo(422),
          () ->
              assertThat(response.body().path("type").asString())
                  .isEqualTo(TYPE_BASE + "validation-failed"),
          () -> assertThat(response.body().path("title").asString()).isEqualTo("Validation Failed"),
          () ->
              assertThat(
                      response
                          .body()
                          .path("errors")
                          .valueStream()
                          .map(field -> field.path("pointer").asString())
                          .toList())
                  .containsExactly("#/email", "#/nickname", "#/password"));
    }

    @Test
    void brokenJson_isBadRequest() throws Exception {
      var response = post("{");

      assertAll(
          () -> assertThat(response.status()).isEqualTo(400),
          () -> assertThat(response.contentType()).startsWith("application/problem+json"),
          () -> assertThat(response.body().has("type")).isFalse());
    }
  }

  private record Response(int status, String contentType, JsonNode body) {}

  private Response post(String body) throws Exception {
    var response =
        HttpClient.newHttpClient()
            .send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/signup"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build(),
                HttpResponse.BodyHandlers.ofString());

    return new Response(
        response.statusCode(),
        response.headers().firstValue("Content-Type").orElseThrow(),
        mapper.readTree(response.body()));
  }
}
