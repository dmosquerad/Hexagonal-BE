package com.architecture.hexagonal.application.architeture;

import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.tngtech.archunit.core.domain.JavaClass.Predicates;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@AnalyzeClasses(packages = "com.architecture.hexagonal.application", importOptions = ImportOption.DoNotIncludeTests.class)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
class ApplicationArchTest {

    @ArchTest
    static final ArchRule application_use_cases_should_be_annotated =
      ArchRuleDefinition.classes()
          .that()
          .resideInAPackage("..application.usecase..")
          .should()
          .beAnnotatedWith(Component.class)
          .because("Use case implementations must carry @Component for component scanning");

    @ArchTest
    static final ArchRule application_use_cases_should_use_bus_contracts =
      ArchRuleDefinition.classes()
          .that()
          .areAnnotatedWith(Component.class)
          .and()
          .resideInAPackage("..application.usecase..")
          .should()
          .implement(
              Predicates.assignableTo(CommandBus.class)
                  .or(Predicates.assignableTo(CommandBus.WithoutInput.class))
                  .or(Predicates.assignableTo(QueryBus.class))
                  .or(Predicates.assignableTo(QueryBus.WithoutInput.class)))
          .because("Use case implementations must implement the matching application bus contract");

    @ArchTest
    static final ArchRule application_use_case_implementations_should_use_impl_package =
        ArchRuleDefinition.classes()
            .that()
            .areAnnotatedWith(Component.class)
            .and()
            .resideInAPackage("..application.usecase..")
            .should()
            .haveSimpleNameEndingWith("Impl")
            .andShould()
            .resideInAPackage("..application.usecase..impl..")
            .because("Use case implementations must use the Impl suffix in an impl package");

    @ArchTest
    static final ArchRule application_services_should_be_annotated =
      ArchRuleDefinition.classes()
          .that()
          .resideInAPackage("..application.service..")
          .should()
          .beAnnotatedWith(Service.class)
          .because("Application service implementations must carry @Service for component scanning");

    @ArchTest
    static final ArchRule application_service_implementations_should_use_impl_package =
        ArchRuleDefinition.classes()
            .that()
            .areAnnotatedWith(Service.class)
            .should()
            .haveSimpleNameEndingWith("Impl")
            .andShould()
            .resideInAPackage("..application.service..impl..")
            .because("Application service implementations must use the Impl suffix in an impl package");

    @ArchTest
        static final ArchRule command_use_cases_should_use_command_bus =
      ArchRuleDefinition.classes()
          .that()
            .areAnnotatedWith(Component.class)
          .and()
            .resideInAPackage("..application.usecase..command..")
          .should()
            .beAssignableTo(CommandBus.class)
          .orShould()
            .beAssignableTo(CommandBus.WithoutInput.class)
            .because("Command use case contracts must use CommandBus");

    @ArchTest
    static final ArchRule query_use_cases_should_use_query_bus =
      ArchRuleDefinition.classes()
          .that()
          .areAnnotatedWith(Component.class)
          .and()
          .resideInAPackage("..application.usecase..query..")
          .should()
            .beAssignableTo(QueryBus.class)
          .orShould()
            .beAssignableTo(QueryBus.WithoutInput.class)
            .because("Query use case contracts must use QueryBus");

    @ArchTest
    static final ArchRule use_case_implementations_should_not_depend_on_outbound_ports =
      ArchRuleDefinition.noClasses()
          .that()
          .resideInAPackage("..application.usecase..")
          .should()
          .dependOnClassesThat(Predicates.resideInAnyPackage("..domain.port.out..")
            .and(DescribedPredicate.not(Predicates.resideInAnyPackage("..domain.port.out.transaction.."))))
          .because("Use cases must access outbound ports through application services, except for transaction boundaries");

  @ArchTest
  static final ArchRule use_case_dependencies_should_be_services_or_transaction_ports =
      ArchRuleDefinition.fields()
          .that()
            .areNotStatic()
            .and()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(Component.class)
            .should()
            .haveRawType(Predicates.resideInAPackage("..application.service..")
                .or(Predicates.resideInAnyPackage("..domain.port.out.transaction..", "..application.mapper..")))
            .because("Use case fields may reference application services, mappers or outbound transaction boundaries");

  @ArchTest
  static final ArchRule application_service_dependencies_should_be_ports =
      ArchRuleDefinition.fields()
            .that()
            .areNotStatic()
            .and()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(Service.class)
            .should()
            .haveRawType(Predicates.resideInAnyPackage("..domain.port.out..", "..application.mapper.."))
            .because("Application service fields may reference outbound ports or application mappers");

}
