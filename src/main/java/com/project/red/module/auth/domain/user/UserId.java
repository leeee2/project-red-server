package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.EntityId;
import jakarta.persistence.Embeddable;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserId extends EntityId {
  private UserId(UUID value) {
    super(value);
  }

  public static UserId create() {
    return new UserId(newValue());
  }

  public static UserId of(@NonNull UUID value) {
    return new UserId(value);
  }
}
