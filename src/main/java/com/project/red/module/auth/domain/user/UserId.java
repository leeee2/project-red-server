package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.BaseId;
import com.project.red.shared.IdGenerator;
import jakarta.persistence.Embeddable;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public final class UserId extends BaseId {
  private UserId(@NonNull UUID value) {
    super(value);
  }

  public static UserId create() {
    return new UserId(IdGenerator.newId());
  }

  public static UserId of(@NonNull UUID value) {
    return new UserId(value);
  }
}
