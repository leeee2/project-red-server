package com.project.red.module.auth.domain.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.github.f4b6a3.uuid.UuidCreator;
import com.project.red.buildingblock.domain.DomainEvent;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NonNull;

@Getter
public class UserRegisteredEvent extends DomainEvent {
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
    return new UserRegisteredEvent(
        UuidCreator.getTimeOrderedEpoch(), Instant.now(), userId.getValue(), role);
  }
}
