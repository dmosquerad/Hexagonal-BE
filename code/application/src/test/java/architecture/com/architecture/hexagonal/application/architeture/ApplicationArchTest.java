package com.architecture.hexagonal.application.architeture;

import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import com.architecture.hexagonal.domain.annotation.ApplicationService;
import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.application.port.in.query.QueryHandler;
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
    static final ArchRule application_use_case_should_be_annotated =
      ArchRuleDefinition.classes()
          .that()
          .resideInAPackage("..application.usecase..impl..")
          .should()
          .beAnnotatedWith(ApplicationUseCase.class)
          .because("Use case implementations must carry @ApplicationUseCase for component scanning");

    @ArchTest
    static final ArchRule application_use_cases_should_be_command_or_query_handlers =
      ArchRuleDefinition.classes()
          .that()
          .areAnnotatedWith(ApplicationUseCase.class)
          .should()
          .implement(
              Predicates.assignableTo(CommandHandler.class)
                  .or(Predicates.assignableTo(QueryHandler.class)))
          .because("Use case implementations must be marked as command or query handlers");

    @ArchTest
    static final ArchRule application_services_should_be_annotated =
      ArchRuleDefinition.classes()
          .that()
          .resideInAPackage("..application.service..impl..")
          .should()
          .beAnnotatedWith(ApplicationService.class)
          .because("Application service implementations must carry @ApplicationService for component scanning");

    @ArchTest
    static final ArchRule use_case_implementations_should_implement_use_case_contract =
      ArchRuleDefinition.classes()
          .that()
          .areAnnotatedWith(ApplicationUseCase.class)
          .should()
          .implement(
              Predicates.resideInAnyPackage(
                  "..application.usecase.."))
          .because("Use case implementations must implement an application use case");

    @ArchTest
    static final ArchRule command_use_case_contracts_should_be_command_handlers =
      ArchRuleDefinition.classes()
          .that()
          .areInterfaces()
          .and()
          .resideInAPackage("..application.usecase..command..")
          .should()
          .beAssignableTo(CommandHandler.class)
          .because("Command use case contracts must be marked with CommandHandler");

    @ArchTest
    static final ArchRule query_use_case_contracts_should_be_query_handlers =
      ArchRuleDefinition.classes()
          .that()
          .areInterfaces()
          .and()
          .resideInAPackage("..application.usecase..query..")
          .should()
          .beAssignableTo(QueryHandler.class)
          .because("Query use case contracts must be marked with QueryHandler");

    @ArchTest
    static final ArchRule use_case_implementations_should_not_depend_on_outbound_ports =
      ArchRuleDefinition.noClasses()
          .that()
          .resideInAPackage("..application.usecase..impl..")
          .should()
          .dependOnClassesThat(Predicates.resideInAnyPackage("..domain.port.out..")
            .and(DescribedPredicate.not(Predicates.resideInAnyPackage("..domain.port.out.transaction.."))))
          .because("Use cases must access outbound ports through application services, except for transaction boundaries");

  @ArchTest
  static final ArchRule use_case_dependencies_should_be_services_or_transaction_ports =
      ArchRuleDefinition.fields()
          .that()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(ApplicationUseCase.class)
            .should()
            .haveRawType(Predicates.resideInAPackage("..application.service..")
                .or(Predicates.resideInAnyPackage("..application.port.in.transaction..")))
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
