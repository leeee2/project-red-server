package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    void member_getsTheMemberRole() {
      assertThat(User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED).getRole())
          .isEqualTo(UserRole.MEMBER);
    }

    @Test
    void newUser_getsANewId() {
      User first = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);
      User second = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      assertThat(first.getId()).isNotNull();
      assertThat(first.getId()).isNotEqualTo(second.getId());
    }

    @Test
    void arguments_landInTheirOwnFields() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      assertThat(user.getEmail()).isSameAs(EMAIL);
      assertThat(user.getPassword()).isSameAs(PASSWORD);
      assertThat(user.getNickname()).isSameAs(NICKNAME);
    }

    @Test
    void registration_recordsOneEvent() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      assertThat(AggregateRootTestAccess.eventsOf(user))
          .singleElement()
          .isInstanceOfSatisfying(
              UserRegisteredEvent.class,
              event -> {
                assertThat(event.getUserId()).isEqualTo(user.getId().getValue());
                assertThat(event.getRole()).isEqualTo(UserRole.MEMBER);
                assertThat(event.getId()).isNotNull();
                assertThat(event.getOccurredAt()).isNotNull();
              });
    }

    @Test
    void takenEmail_isRejected() {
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
    void admin_getsTheAdminRole() {
      assertThat(User.registerAdmin(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED).getRole())
          .isEqualTo(UserRole.ADMIN);
    }
  }

  @Nested
  class ChangeNickname {
    @Test
    void newNickname_replacesTheOld() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

      user.changeNickname(Nickname.of("changed"));

      assertThat(user.getNickname()).isEqualTo(Nickname.of("changed"));
    }

    @Test
    void null_isRejected() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME, NOT_DUPLICATED);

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
