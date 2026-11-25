package com.project.red.buildingblock.domain;

import java.util.Collection;

public final class AggregateRootEvents {
  private AggregateRootEvents() {}

  public static Collection<DomainEvent> of(AggregateRoot root) {
    return root.domainEvents();
  }
}
