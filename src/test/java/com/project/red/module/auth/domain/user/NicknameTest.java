package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NicknameTest {
  @Nested
  class Of {
    @ParameterizedTest
    @ValueSource(strings = {"a", "12345678901234567890"})
    void oneToTwentyCharacters_areAccepted(String value) {
      assertThat(Nickname.of(value).getValue()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void blank_isRejected(String value) {
      assertThatThrownBy(() -> Nickname.of(value))
          .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void twentyOneCharacters_isRejected() {
      assertThatThrownBy(() -> Nickname.of("123456789012345678901"))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasMessageContaining("20");
    }
  }
}
