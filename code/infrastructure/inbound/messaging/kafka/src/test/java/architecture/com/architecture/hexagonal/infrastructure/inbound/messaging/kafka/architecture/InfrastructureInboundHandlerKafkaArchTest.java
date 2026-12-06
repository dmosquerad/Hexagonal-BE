package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AnalyzeClasses(packages = "com.architecture.hexagonal.infrastructure.inbound.messaging.kafka", importOptions = ImportOption.DoNotIncludeTests.class)
class InfrastructureInboundHandlerKafkaArchTest {

  @ArchTest
  static final ArchRule consumers_should_reside_in_consumer_package =
      ArchRuleDefinition.classes()
          .that()
          .haveSimpleNameEndingWith("ConsumerImpl")
          .should()
          .resideInAPackage("..infrastructure.inbound.messaging.kafka.consumer..")
          .because("Kafka consumers must be grouped under the consumer package");

}
