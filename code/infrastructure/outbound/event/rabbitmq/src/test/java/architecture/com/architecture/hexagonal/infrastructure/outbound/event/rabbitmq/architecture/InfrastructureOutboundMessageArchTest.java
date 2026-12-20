package com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq.architecture;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

@AnalyzeClasses(packages = "com.architecture.hexagonal.infrastructure.outbound.event.rabbitmq", importOptions = ImportOption.DoNotIncludeTests.class)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
class InfrastructureOutboundMessageArchTest {

    @ArchTest
    static final ArchRule publishers_should_reside_in_adapter_package =
        ArchRuleDefinition.classes()
            .that()
            .haveSimpleNameEndingWith("EventPublisher")
            .should()
            .resideInAPackage("..infrastructure.outbound.event.rabbitmq.adapter..")
            .because("Domain event adapters must be grouped under the adapter package");

    @ArchTest
    static final ArchRule senders_should_reside_in_sender_package =
        ArchRuleDefinition.classes()
            .that()
            .haveSimpleNameEndingWith("MessageSender")
            .should()
            .resideInAPackage("..infrastructure.outbound.event.rabbitmq.sender..")
            .because("Message senders must be grouped under the sender package");
}
