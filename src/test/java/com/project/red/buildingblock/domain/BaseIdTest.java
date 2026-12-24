package com.project.red.buildingblock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

final class BaseIdTest {
  static final class FirstId extends BaseId {
    FirstId(UUID value) {
      super(value);
    }
  }

  static final class SecondId extends BaseId {
    SecondId(UUID value) {
      super(value);
    }
  }

  @Nested
  final class Constructor {
    @Test
    void null_isRejected() {
      assertThatThrownBy(() -> new FirstId(null)).isInstanceOf(NullPointerException.class);
    }
  }

  @Nested
  final class Equals {
    @Test
    void sameTypeAndValue_isTrue() {
      var value = UUID.randomUUID();

      assertThat(new FirstId(value)).isEqualTo(new FirstId(value));
    }

    @Test
    void differentValue_isFalse() {
      assertThat(new FirstId(UUID.randomUUID())).isNotEqualTo(new FirstId(UUID.randomUUID()));
    }

    @Test
    void differentIdType_isFalse() {
      var value = UUID.randomUUID();

      assertThat(new FirstId(value)).isNotEqualTo(new SecondId(value));
      assertThat(new SecondId(value)).isNotEqualTo(new FirstId(value));
    }
  }

  @Nested
  final class HashCode {
    @Test
    void equalIds_shareTheSameHashCode() {
      var value = UUID.randomUUID();

      assertThat(new FirstId(value)).hasSameHashCodeAs(new FirstId(value));
    }
  }
}
