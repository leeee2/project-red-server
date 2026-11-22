package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Embeddable
@Getter
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Password extends ValueObject {
  private String value;

  private Password(@NonNull String value) {
    this.value = value;
  }

  public static Password of(@NonNull String value) {
    checkRule(new PasswordStrengthRule(value));

    return new Password(value);
  }
}
