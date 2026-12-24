package com.project.red;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

final class ModularityTest {
  private static final String WRAPPER = "module";

  private static final ApplicationModules MODULES = ApplicationModules.of(RedApplication.class);

  @Test
  void printsAndVerifiesModuleStructure() {
    MODULES.forEach(System.out::println);
    MODULES.verify();
  }

  @Test
  void everyPackageUnderTheWrapperIsItsOwnModule() {
    MODULES
        .getModuleByName(WRAPPER)
        .ifPresent(wrapper ->
            wrapper.getBasePackage().getDirectSubPackages().stream()
                .filter(pkg -> pkg.getAnnotation(ApplicationModule.class).isEmpty())
                .forEach(pkg -> fail(pkg.getName() + " needs @ApplicationModule")));
  }
}
