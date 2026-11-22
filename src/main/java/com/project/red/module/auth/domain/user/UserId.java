package com.project.red.module.auth.domain.user;

import com.github.f4b6a3.uuid.UuidCreator;
import com.project.red.buildingblock.domain.ValueObject;
import jakarta.persistence.Embeddable;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Embeddable
@Getter
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserId extends ValueObject {
  private UUID value;

  private UserId(@NonNull UUID value) {
    this.value = value;
  }

  public static UserId create() {
    return new UserId(UuidCreator.getTimeOrderedEpoch());
  }

  public static UserId of(@NonNull UUID value) {
    return new UserId(value);
  }
}
