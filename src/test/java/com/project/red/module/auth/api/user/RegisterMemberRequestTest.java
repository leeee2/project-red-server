package com.project.red.module.auth.api.user;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

final class RegisterMemberRequestTest {
  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  private static List<String> violatedFields(String email, String password, String nickname) {
    return VALIDATOR.validate(new RegisterMemberRequest(email, password, nickname)).stream()
        .map(violation -> violation.getPropertyPath().toString())
        .sorted()
        .toList();
  }

  @Nested
  final class EmailConstraints {
    @ParameterizedTest
    @ValueSource(strings = {"a@b.c", "first.last@mail.example.co.kr"})
    void wellFormedAddress_passes(String value) {
      assertThat(violatedFields(value, "abcd1234", "nick")).isEmpty();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(
        strings = {
          "",
          "   ",
          "nope",
          "a@b",
          "@example.com",
          "user@.com",
          "us er@example.com",
          "a@@b.com"
        })
    void malformedAddress_violatesEmailOnly(String value) {
      assertThat(violatedFields(value, "abcd1234", "nick")).containsExactly("email");
    }
  }

  @Nested
  final class PasswordConstraints {
    @ParameterizedTest
    @ValueSource(strings = {"abcd1234", "a1234567", "secret99"})
    void eightCharactersWithLettersAndDigits_passes(String value) {
      assertThat(violatedFields("a@b.c", value, "nick")).isEmpty();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   ", "a1b2c3d", "abcdefgh", "12345678"})
    void weakPassword_violatesPasswordOnly(String value) {
      assertThat(violatedFields("a@b.c", value, "nick")).containsExactly("password");
    }
  }

  @Nested
  final class NicknameConstraints {
    @ParameterizedTest
    @ValueSource(strings = {"n", "01234567890123456789"})
    void withinLength_passes(String value) {
      assertThat(violatedFields("a@b.c", "abcd1234", value)).isEmpty();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   ", "012345678901234567890"})
    void blankOrTooLong_violatesNicknameOnly(String value) {
      assertThat(violatedFields("a@b.c", "abcd1234", value)).containsExactly("nickname");
    }
  }

  @Nested
  final class EveryField {
    @ParameterizedTest
    @NullSource
    void allMissing_violateEveryField(String value) {
      assertThat(violatedFields(value, value, value))
          .containsExactly("email", "nickname", "password");
    }
  }
}
