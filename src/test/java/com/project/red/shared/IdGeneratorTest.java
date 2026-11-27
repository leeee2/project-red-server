package com.project.red.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class IdGeneratorTest {
  @Nested
  class NewId {
    @Test
    void generatedId_isUuidVersionSeven() {
      assertThat(IdGenerator.newId().version()).isEqualTo(7);
    }

    @Test
    void consecutiveIds_increaseInOrder() {
      var first = IdGenerator.newId();
      var second = IdGenerator.newId();

      assertThat(first.toString()).isLessThan(second.toString());
    }
  }
}
