package com.project.red.module.auth.domain.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.project.red.buildingblock.domain.DomainEvent;
import com.project.red.shared.IdGenerator;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NonNull;

@Getter
public final class UserRegisteredEvent extends DomainEvent {
  private final UUID userId;
  private final UserRole role;

  @JsonCreator
  UserRegisteredEvent(
      @NonNull UUID id, @NonNull Instant occurredAt, @NonNull UUID userId, @NonNull UserRole role) {
    super(id, occurredAt);
    this.userId = userId;
    this.role = role;
  }

  static UserRegisteredEvent of(@NonNull UserId userId, @NonNull UserRole role) {
    return new UserRegisteredEvent(IdGenerator.newId(), Instant.now(), userId.getValue(), role);
  }
}
