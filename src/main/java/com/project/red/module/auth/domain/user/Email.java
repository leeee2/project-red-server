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
public class Email extends ValueObject {
  private String value;

  private Email(@NonNull String value) {
    this.value = value;
  }

  public static Email of(@NonNull String value) {
    checkRule(new EmailFormatRule(value));

    return new Email(value);
  }
}
