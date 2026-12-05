package com.architecture.hexagonal.boot.architecture;

import com.tngtech.archunit.core.domain.JavaClass.Predicates;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AnalyzeClasses(packages = "com.architecture.hexagonal", importOptions = ImportOption.DoNotIncludeTests.class)
class InfrastructureArchTest {

  @ArchTest
  static final ArchRule adapters_should_reside_in_infrastructure_outbound_and_port_on_application =
      ArchRuleDefinition.classes()
          .that()
          .haveSimpleNameEndingWith("AdapterImpl")
          .and()
          .resideInAnyPackage("..infrastructure.outbound..")
          .should().implement(Predicates.resideInAnyPackage("..application.port..", "..domain.port.out.."))
          .because("Outbound classes named *AdapterImpl must implement an outbound port");

  @ArchTest
  static final ArchRule inbound_entry_points_should_depend_on_inbound_adapters =
      ArchRuleDefinition.classes()
          .that()
          .areAnnotatedWith(RestController.class)
          .or()
          .areAnnotatedWith(Controller.class)
          .or()
          .resideInAPackage("..infrastructure.inbound.handler.kafka.consumer..")
          .or()
          .areAssignableTo(SchedulingConfigurer.class)
          .and()
          .areNotInterfaces()
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..infrastructure.inbound..adapter..")
          .because("Inbound entry points must depend on inbound adapters");

  @ArchTest
  static final ArchRule inbound_adapters_should_depend_on_application_use_cases =
      ArchRuleDefinition.classes()
          .that()
          .haveSimpleNameEndingWith("AdapterImpl")
          .and()
          .resideInAPackage("..infrastructure.inbound..adapter..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..application.usecase..")
          .because("Inbound adapters must depend on application use-cases");

}