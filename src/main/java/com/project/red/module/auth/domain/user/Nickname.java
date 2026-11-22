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
public class Nickname extends ValueObject {
  private String value;

  private Nickname(@NonNull String value) {
    this.value = value;
  }

  public static Nickname of(@NonNull String value) {
    checkRule(new NicknameLengthRule(value));

    return new Nickname(value);
  }
}
