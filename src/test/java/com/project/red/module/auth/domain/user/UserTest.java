package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.project.red.buildingblock.domain.AggregateRootTestAccess;
import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserTest {
  private static final Email EMAIL = Email.of("user@example.com");
  private static final Nickname NICKNAME = Nickname.of("nickname");
  private static final EncodedPassword PASSWORD = EncodedPassword.of("{bcrypt}$2a$10$hash");
  private static final EmailDuplicationChecker NOT_DUPLICATED = email -> false;
  private static final EmailDuplicationChecker DUPLICATED = email -> true;

  @Nested
  class RegisterMember {
    @Test
    void validArguments_registerTheMember() {
      var user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      var events = AggregateRootTestAccess.eventsOf(user);

      assertThat(events).singleElement().isInstanceOf(UserRegisteredEvent.class);

      var event = (UserRegisteredEvent) events.iterator().next();

      assertAll(
          () -> assertThat(user.getId()).isNotNull(),
          () -> assertThat(user.getEmail()).isSameAs(EMAIL),
          () -> assertThat(user.getPassword()).isSameAs(PASSWORD),
          () -> assertThat(user.getNickname()).isSameAs(NICKNAME),
          () -> assertThat(user.getRole()).isEqualTo(UserRole.MEMBER),
          () -> assertThat(event.getUserId()).isEqualTo(user.getId().getValue()),
          () -> assertThat(event.getRole()).isEqualTo(UserRole.MEMBER),
          () -> assertThat(event.getId()).isNotNull(),
          () -> assertThat(event.getOccurredAt()).isNotNull());
    }

    @Test
    void duplicateEmail_isRejected() {
      assertThatThrownBy(() -> User.registerMember(EMAIL, PASSWORD, NICKNAME, DUPLICATED))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasMessageContaining("already in use");
    }

    @Test
    void nullArgument_isRejected() {
      assertThatThrownBy(() -> User.registerMember(null, PASSWORD, NICKNAME, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, null, NICKNAME, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, PASSWORD, null, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, PASSWORD, NICKNAME, null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  class RegisterAdmin {
    @Test
    void validArguments_registerTheAdmin() {
      var user = User.registerAdmin(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      var events = AggregateRootTestAccess.eventsOf(user);

      assertThat(events).singleElement().isInstanceOf(UserRegisteredEvent.class);

      var event = (UserRegisteredEvent) events.iterator().next();

      assertAll(
          () -> assertThat(user.getId()).isNotNull(),
          () -> assertThat(user.getEmail()).isSameAs(EMAIL),
          () -> assertThat(user.getPassword()).isSameAs(PASSWORD),
          () -> assertThat(user.getNickname()).isSameAs(NICKNAME),
          () -> assertThat(user.getRole()).isEqualTo(UserRole.ADMIN),
          () -> assertThat(event.getUserId()).isEqualTo(user.getId().getValue()),
          () -> assertThat(event.getRole()).isEqualTo(UserRole.ADMIN),
          () -> assertThat(event.getId()).isNotNull(),
          () -> assertThat(event.getOccurredAt()).isNotNull());
    }

    @Test
    void duplicateEmail_isRejected() {
      assertThatThrownBy(() -> User.registerAdmin(EMAIL, PASSWORD, NICKNAME, DUPLICATED))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasMessageContaining("already in use");
    }

    @Test
    void nullArgument_isRejected() {
      assertThatThrownBy(() -> User.registerAdmin(null, PASSWORD, NICKNAME, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerAdmin(EMAIL, null, NICKNAME, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerAdmin(EMAIL, PASSWORD, null, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerAdmin(EMAIL, PASSWORD, NICKNAME, null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  class ChangeNickname {
    @Test
    void newNickname_replacesTheOld() {
      var user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      user.changeNickname(Nickname.of("changed"));

      assertThat(user.getNickname()).isEqualTo(Nickname.of("changed"));
    }

    @Test
    void null_isRejected() {
      var user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      assertThatThrownBy(() -> user.changeNickname(null)).isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  class Constructor {
    @Test
    void jpaConstructor_recordsNoEvent() {
      assertThat(AggregateRootTestAccess.eventsOf(new User())).isEmpty();
    }
  }
}
