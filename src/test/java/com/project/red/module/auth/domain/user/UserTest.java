package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.project.red.buildingblock.domain.AggregateRootTestAccess;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserTest {
  private static final Email EMAIL = Email.of("user@example.com");
  private static final Nickname NICKNAME = Nickname.of("닉네임");
  private static final EncodedPassword PASSWORD = EncodedPassword.of("{bcrypt}$2a$10$hash");

  @Nested
  class RegisterMember {
    @Test
    void member_getsTheMemberRole() {
      assertThat(User.registerMember(EMAIL, PASSWORD, NICKNAME).getRole())
          .isEqualTo(UserRole.MEMBER);
    }

    @Test
    void newUser_getsANewId() {
      User first = User.registerMember(EMAIL, PASSWORD, NICKNAME);
      User second = User.registerMember(EMAIL, PASSWORD, NICKNAME);

      assertThat(first.getId()).isNotNull();
      assertThat(first.getId()).isNotEqualTo(second.getId());
    }

    @Test
    void arguments_landInTheirOwnFields() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME);

      assertThat(user.getEmail()).isSameAs(EMAIL);
      assertThat(user.getPassword()).isSameAs(PASSWORD);
      assertThat(user.getNickname()).isSameAs(NICKNAME);
    }

    @Test
    void registration_recordsOneEvent() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME);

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
    void nullArgument_isRejected() {
      assertThatThrownBy(() -> User.registerMember(null, PASSWORD, NICKNAME))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, null, NICKNAME))
          .isInstanceOf(NullPointerException.class);
      assertThatThrownBy(() -> User.registerMember(EMAIL, PASSWORD, null))
          .isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  class RegisterAdmin {
    @Test
    void admin_getsTheAdminRole() {
      assertThat(User.registerAdmin(EMAIL, PASSWORD, NICKNAME).getRole()).isEqualTo(UserRole.ADMIN);
    }
  }

  @Nested
  class ChangeNickname {
    @Test
    void newNickname_replacesTheOld() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME);

      user.changeNickname(Nickname.of("바뀜"));

      assertThat(user.getNickname()).isEqualTo(Nickname.of("바뀜"));
    }

    @Test
    void null_isRejected() {
      User user = User.registerMember(EMAIL, PASSWORD, NICKNAME);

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
