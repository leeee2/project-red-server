package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.project.red.buildingblock.domain.AggregateRootTestAccess;
import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

final class UserTest {
  private static final String EMAIL = "user@example.com";
  private static final String NICKNAME = "nickname";
  private static final String RAW_PASSWORD = "abcd1234";
  private static final String ENCODED_PASSWORD = "{bcrypt}abcd1234";
  private static final PasswordHasher HASHER = rawPassword -> "{bcrypt}" + rawPassword;
  private static final EmailDuplicationChecker NOT_DUPLICATED = email -> false;
  private static final EmailDuplicationChecker DUPLICATED = email -> true;

  @Nested
  final class RegisterMember {
    @Test
    void validArguments_registerTheMember() {
      var user = User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, NOT_DUPLICATED);

      var events = AggregateRootTestAccess.eventsOf(user);

      assertThat(events).singleElement().isInstanceOf(UserRegisteredEvent.class);

      var event = (UserRegisteredEvent) events.iterator().next();

      assertAll(
          () -> assertThat(user.getId()).isNotNull(),
          () -> assertThat(user.getEmail()).isEqualTo(EMAIL),
          () -> assertThat(user.getPassword()).isEqualTo(ENCODED_PASSWORD),
          () -> assertThat(user.getNickname()).isEqualTo(NICKNAME),
          () -> assertThat(user.getRole()).isEqualTo(UserRole.MEMBER),
          () -> assertThat(event.getUserId()).isEqualTo(user.getId().getValue()),
          () -> assertThat(event.getRole()).isEqualTo(UserRole.MEMBER),
          () -> assertThat(event.getId()).isNotNull(),
          () -> assertThat(event.getOccurredAt()).isNotNull());
    }

    @Test
    void duplicateEmail_isRejected() {
      assertThatThrownBy(
              () -> User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, DUPLICATED))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasFieldOrPropertyWithValue("problemType", "email-duplicated")
          .hasMessageContaining("already in use");
    }

    @Test
    void duplicateEmail_skipsHashing() {
      var hashCalls = new AtomicInteger();
      PasswordHasher counting =
          rawPassword -> {
            hashCalls.incrementAndGet();

            return "{bcrypt}" + rawPassword;
          };

      assertThatThrownBy(
              () -> User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, counting, DUPLICATED))
          .isInstanceOf(BusinessRuleViolationException.class);

      assertThat(hashCalls).hasValue(0);
    }

    @Test
    void nullArgument_isRejected() {
      assertThatThrownBy(
              () -> User.registerMember(null, RAW_PASSWORD, NICKNAME, HASHER, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, null, NICKNAME, HASHER, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(
              () -> User.registerMember(EMAIL, RAW_PASSWORD, null, HASHER, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(
              () -> User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, null, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  final class RegisterAdmin {
    @Test
    void validArguments_registerTheAdmin() {
      var user = User.registerAdmin(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, NOT_DUPLICATED);

      var events = AggregateRootTestAccess.eventsOf(user);

      assertThat(events).singleElement().isInstanceOf(UserRegisteredEvent.class);

      var event = (UserRegisteredEvent) events.iterator().next();

      assertAll(
          () -> assertThat(user.getId()).isNotNull(),
          () -> assertThat(user.getEmail()).isEqualTo(EMAIL),
          () -> assertThat(user.getPassword()).isEqualTo(ENCODED_PASSWORD),
          () -> assertThat(user.getNickname()).isEqualTo(NICKNAME),
          () -> assertThat(user.getRole()).isEqualTo(UserRole.ADMIN),
          () -> assertThat(event.getUserId()).isEqualTo(user.getId().getValue()),
          () -> assertThat(event.getRole()).isEqualTo(UserRole.ADMIN),
          () -> assertThat(event.getId()).isNotNull(),
          () -> assertThat(event.getOccurredAt()).isNotNull());
    }

    @Test
    void duplicateEmail_isRejected() {
      assertThatThrownBy(
              () -> User.registerAdmin(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, DUPLICATED))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasFieldOrPropertyWithValue("problemType", "email-duplicated")
          .hasMessageContaining("already in use");
    }

    @Test
    void nullArgument_isRejected() {
      assertThatThrownBy(
              () -> User.registerAdmin(null, RAW_PASSWORD, NICKNAME, HASHER, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerAdmin(EMAIL, null, NICKNAME, HASHER, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(
              () -> User.registerAdmin(EMAIL, RAW_PASSWORD, null, HASHER, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(
              () -> User.registerAdmin(EMAIL, RAW_PASSWORD, NICKNAME, null, NOT_DUPLICATED))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerAdmin(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  final class ChangeNickname {
    @Test
    void newNickname_replacesTheOld() {
      var user = User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, NOT_DUPLICATED);

      user.changeNickname("changed");

      assertThat(user.getNickname()).isEqualTo("changed");
    }

    @Test
    void null_isRejected() {
      var user = User.registerMember(EMAIL, RAW_PASSWORD, NICKNAME, HASHER, NOT_DUPLICATED);

      assertThatThrownBy(() -> user.changeNickname(null)).isInstanceOf(NullPointerException.class);
    }
  }
}
