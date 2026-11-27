package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import org.junit.jupiter.api.Nested;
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
}
