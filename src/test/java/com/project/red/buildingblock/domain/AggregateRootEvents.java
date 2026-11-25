package com.project.red.buildingblock.domain;

import java.util.Collection;

/**
 * AggregateRoot.domainEvents() 는 protected 라 다른 패키지의 테스트에서 부를 수 없다. protected 는 같은 패키지에도 열리므로, 이
 * 패키지에 둔 접근자를 통해 꺼낸다.
 */
public final class AggregateRootEvents {
  private AggregateRootEvents() {}

  public static Collection<DomainEvent> of(AggregateRoot root) {
    return root.domainEvents();
  }
}
