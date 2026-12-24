package com.project.red.module.auth.application.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.project.red.TestcontainersConfiguration;
import com.project.red.buildingblock.application.CommandHandler;
import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import com.project.red.module.auth.domain.user.UserRegisteredEvent;
import com.project.red.module.auth.domain.user.UserRole;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@RecordApplicationEvents
final class RegisterMemberCommandHandlerTest {
  @Autowired CommandHandler<RegisterMemberCommand, RegisterMemberResult> handler;
  @Autowired JdbcTemplate jdbc;
  @Autowired ApplicationEvents events;

  @Nested
  final class Handle {
    @Test
    void validCommand_registersTheMember() {
      var result =
          handler.handle(
              new RegisterMemberCommand("registered@test.com", "abcd1234", "registered"));

      var row =
          jdbc.queryForMap("select * from users where user_id = ?", result.userId().getValue());

      var registered = events.stream(UserRegisteredEvent.class).toList();

      assertThat(registered).hasSize(1);

      var event = registered.getFirst();

      assertAll(
          () -> assertThat(row.get("email")).isEqualTo("registered@test.com"),
          () -> assertThat(row.get("nickname")).isEqualTo("registered"),
          () -> assertThat(row.get("role")).isEqualTo("MEMBER"),
          () -> assertThat((String) row.get("password")).startsWith("{bcrypt}"),
          () -> assertThat((String) row.get("password")).doesNotContain("abcd1234"),
          () -> assertThat(row.get("created_at")).isNotNull(),
          () -> assertThat(row.get("updated_at")).isNotNull(),
          () -> assertThat(event.getUserId()).isEqualTo(result.userId().getValue()),
          () -> assertThat(event.getRole()).isEqualTo(UserRole.MEMBER),
          () -> assertThat(event.getId()).isNotNull(),
          () -> assertThat(event.getOccurredAt()).isNotNull());
    }

    @Test
    void duplicateEmail_isRejected() {
      handler.handle(new RegisterMemberCommand("dup@test.com", "abcd1234", "first"));

      assertThatThrownBy(
              () -> handler.handle(new RegisterMemberCommand("dup@test.com", "abcd1234", "second")))
          .isInstanceOf(BusinessRuleViolationException.class);
      assertThat(
              jdbc.queryForObject(
                  "select count(*) from users where email = ?", Integer.class, "dup@test.com"))
          .isEqualTo(1);
    }
  }
}
