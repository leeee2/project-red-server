package com.project.red.module.auth.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PasswordTest {
  @Nested
  class Of {
    @Test
    void eightCharactersWithLettersAndDigits_isAccepted() {
      assertThat(Password.of("abcd1234").getValue()).isEqualTo("abcd1234");
    }

    @Test
    void shorterThanEight_isRejected() {
      assertThatThrownBy(() -> Password.of("a1b2c3d"))
          .isInstanceOf(BusinessRuleViolationException.class)
          .hasMessageContaining("8");
    }

    @Test
    void lettersOnly_isRejected() {
      assertThatThrownBy(() -> Password.of("abcdefgh"))
          .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void digitsOnly_isRejected() {
      assertThatThrownBy(() -> Password.of("12345678"))
          .isInstanceOf(BusinessRuleViolationException.class);
    }
  }
}
