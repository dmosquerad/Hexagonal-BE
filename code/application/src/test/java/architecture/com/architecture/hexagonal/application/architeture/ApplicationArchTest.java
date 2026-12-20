package com.architecture.hexagonal.application.architeture;

import com.architecture.hexagonal.application.port.in.command.CommandBus;
import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.tngtech.archunit.core.domain.JavaClass.Predicates;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;

@AnalyzeClasses(packages = "com.architecture.hexagonal.application", importOptions = ImportOption.DoNotIncludeTests.class)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
class ApplicationArchTest {

    @ArchTest
    static final ArchRule application_use_cases_should_be_annotated =
      ArchRuleDefinition.classes()
          .that()
          .resideInAPackage("..application.usecase..")
          .should()
          .beAnnotatedWith(ApplicationUseCase.class)
          .because("Use case implementations must carry @ApplicationUseCase for component scanning");

    @ArchTest
    static final ArchRule application_use_cases_should_use_bus_contracts =
      ArchRuleDefinition.classes()
          .that()
          .areAnnotatedWith(ApplicationUseCase.class)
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
            .areAnnotatedWith(ApplicationUseCase.class)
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
          .beAnnotatedWith(ApplicationService.class)
          .because("Application service implementations must carry @ApplicationService for component scanning");

    @ArchTest
    static final ArchRule application_service_implementations_should_use_impl_package =
        ArchRuleDefinition.classes()
            .that()
            .areAnnotatedWith(ApplicationService.class)
            .should()
            .haveSimpleNameEndingWith("Impl")
            .andShould()
            .resideInAPackage("..application.service..impl..")
            .because("Application service implementations must use the Impl suffix in an impl package");

    @ArchTest
        static final ArchRule command_use_cases_should_use_command_bus =
      ArchRuleDefinition.classes()
          .that()
            .areAnnotatedWith(ApplicationUseCase.class)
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
          .areAnnotatedWith(ApplicationUseCase.class)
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
            .areAnnotatedWith(ApplicationUseCase.class)
            .should()
            .haveRawType(Predicates.resideInAPackage("..application.service..")
                .or(Predicates.resideInAnyPackage("..domain.port.out.transaction..")))
            .because("Use case fields may reference application services or outbound transaction boundaries");

  @ArchTest
  static final ArchRule application_service_dependencies_should_be_ports =
      ArchRuleDefinition.fields()
            .that()
            .areNotStatic()
            .and()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(ApplicationService.class)
            .should()
            .haveRawType(Predicates.resideInAnyPackage("..domain.port.out.."))
            .because("Application service fields may reference outbound ports");

}
