package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@AnalyzeClasses(
    packages = "com.architecture.hexagonal.infrastructure.inbound.job.scheduled",
    importOptions = ImportOption.DoNotIncludeTests.class)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SchedulerArchTest {

  @ArchTest
  static final ArchRule scheduler_configuration_should_enable_scheduling =
      ArchRuleDefinition.classes()
          .that()
          .haveSimpleName("SchedulerConfig")
          .should()
          .beAnnotatedWith("org.springframework.context.annotation.Configuration")
          .andShould()
          .beAnnotatedWith("org.springframework.scheduling.annotation.EnableScheduling")
          .andShould()
          .resideInAPackage("..infrastructure.inbound.job.scheduled.config..");

  @ArchTest
  static final ArchRule inbox_scheduler_should_be_a_component =
      ArchRuleDefinition.classes()
          .that()
          .haveSimpleName("InboxSchedulerImpl")
          .should()
          .beAnnotatedWith("org.springframework.stereotype.Component")
          .andShould()
          .resideInAPackage("..scheduled.executor.inbox.impl..")
          .because("The inbox scheduler is a Spring-managed component");

  @ArchTest
  static final ArchRule outbox_scheduler_should_be_a_component =
      ArchRuleDefinition.classes()
          .that()
          .haveSimpleName("OutboxSchedulerImpl")
          .should()
          .beAnnotatedWith("org.springframework.stereotype.Component")
          .andShould()
          .resideInAPackage("..scheduled.executor.outbox.impl..")
          .because("The outbox scheduler is a Spring-managed component");
}
