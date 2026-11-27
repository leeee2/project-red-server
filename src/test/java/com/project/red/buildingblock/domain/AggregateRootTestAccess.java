package com.project.red.buildingblock.domain;

import java.util.Collection;
import lombok.NonNull;

public final class AggregateRootTestAccess {
  private AggregateRootTestAccess() {}

  public static Collection<DomainEvent> eventsOf(@NonNull AggregateRoot root) {
    return root.domainEvents();
  }
}
