package com.project.red.buildingblock.domain;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NonNull;

@Getter
public abstract class DomainEvent {
  private final UUID id;
  private final Instant occurredAt;

  protected DomainEvent(@NonNull UUID id, @NonNull Instant occurredAt) {
    this.id = id;
    this.occurredAt = occurredAt;
  }
}
