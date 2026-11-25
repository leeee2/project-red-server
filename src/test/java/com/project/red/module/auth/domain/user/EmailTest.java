package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {
  @Nested
  class Of {
    @ParameterizedTest
    @ValueSource(strings = {"a@b.c", "first.last@mail.example.co.kr"})
    void wellFormedAddress_isAccepted(String value) {
      assertThat(Email.of(value).getValue()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(
        strings = {"nope", "a@b", "@example.com", "user@.com", "us er@example.com", "a@@b.com"})
    void malformedAddress_isRejected(String value) {
      assertThatThrownBy(() -> Email.of(value))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasMessageContaining("email address");
    }
  }

  @Nested
  class Equals {
    @Test
    void sameValue_isTrue() {
      assertThat(Email.of("user@example.com")).isEqualTo(Email.of("user@example.com"));
    }

    @Test
    void differentValue_isFalse() {
      assertThat(Email.of("user@example.com")).isNotEqualTo(Email.of("other@example.com"));
    }
  }

  @Nested
  class HashCode {
    @Test
    void equalEmails_shareTheSameHashCode() {
      assertThat(Email.of("user@example.com")).hasSameHashCodeAs(Email.of("user@example.com"));
    }
  }
}
