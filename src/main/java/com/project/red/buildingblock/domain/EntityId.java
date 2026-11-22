package com.project.red.buildingblock.domain;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Getter
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class EntityId {
  private UUID value;

  protected EntityId(@NonNull UUID value) {
    this.value = value;
  }

  protected static UUID newValue() {
    return UuidCreator.getTimeOrderedEpoch();
  }

  @Override
  public final boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (other == null || getClass() != other.getClass()) {
      return false;
    }
    return value.equals(((EntityId) other).value);
  }

  @Override
  public final int hashCode() {
    return value.hashCode();
  }
}
