package com.project.red.buildingblock.domain;

import java.util.Collection;

public final class AggregateRootTestAccess {
  private AggregateRootTestAccess() {}

  public static Collection<DomainEvent> eventsOf(AggregateRoot root) {
    return root.domainEvents();
  }
}
