package jp.co.fullness.expense;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimFactoryImpl;
import jp.co.fullness.expense.shared.adapter.Adapter;

/**
 * 層の依存を検証する（architecture.md「1. 層構成」、D-055、D-059、D-074、D-075、D-093、D-094、D-096）。
 *
 * <p>検証の対象は、src/main のクラスだけとする。
 */
class LayerDependencyTest {

	private static final String DOMAIN = "jp.co.fullness.expense.domain..";
	private static final String APPLICATION = "jp.co.fullness.expense.application..";
	private static final String INTERACTOR = "jp.co.fullness.expense.application.interactor..";
	private static final String APPLICATION_ADAPTER = "jp.co.fullness.expense.application.adapter..";
	private static final String DOMAIN_MODEL = "jp.co.fullness.expense.domain.model..";
	private static final String DOMAIN_SERVICE = "jp.co.fullness.expense.domain.service..";
	private static final String DOMAIN_REPOSITORY = "jp.co.fullness.expense.domain.repository..";
	private static final String DOMAIN_FACTORY = "jp.co.fullness.expense.domain.factory..";
	private static final String INFRASTRUCTURE = "jp.co.fullness.expense.infrastructure..";
	private static final String PRESENTATION = "jp.co.fullness.expense.presentation..";
	private static final String CONFIG = "jp.co.fullness.expense.config..";
	private static final String SHARED = "jp.co.fullness.expense.shared..";
	private static final String SHARED_ADAPTER = "jp.co.fullness.expense.shared.adapter..";
	private static final String ADAPTER = "..adapter..";
	private static final String OPEN_API = "io.swagger..";

	private static JavaClasses importedClasses;

	@BeforeAll
	static void importClasses() {
		importedClasses = new ClassFileImporter()
				.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
				.importPackages("jp.co.fullness.expense");
	}

	@Test
	void domainDoesNotDependOnSpringOrJpa() {
		noClasses().that().resideInAPackage(DOMAIN)
				.should().dependOnClassesThat()
				.resideInAnyPackage("org.springframework..", "jakarta.persistence..", "org.hibernate..")
				.as("ドメイン層は、Spring と JPA に依存しない")
				.check(importedClasses);
	}

	@Test
	void domainDoesNotDependOnOtherLayers() {
		noClasses().that().resideInAPackage(DOMAIN)
				.should().dependOnClassesThat()
				.resideInAnyPackage(APPLICATION, INFRASTRUCTURE, PRESENTATION, CONFIG)
				.as("ドメイン層は、他の層（アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定）に依存しない")
				.check(importedClasses);
	}

	@Test
	void domainDependsOnlyOnJavaStandardLibraryAndItself() {
		classes().that().resideInAPackage(DOMAIN)
				.should().onlyDependOnClassesThat()
				.resideInAnyPackage("java..", DOMAIN)
				.as("ドメイン層は、Java の標準ライブラリと、ドメイン層自身だけに依存する")
				.check(importedClasses);
	}

	@Test
	void applicationDoesNotDependOnInfrastructureOrPresentation() {
		noClasses().that().resideInAPackage(APPLICATION)
				.should().dependOnClassesThat()
				.resideInAnyPackage(INFRASTRUCTURE, PRESENTATION)
				.as("アプリケーション層は、インフラストラクチャ層とプレゼンテーション層に依存しない")
				.check(importedClasses);
	}

	@Test
	void presentationDoesNotDependOnInfrastructure() {
		noClasses().that().resideInAPackage(PRESENTATION)
				.should().dependOnClassesThat()
				.resideInAPackage(INFRASTRUCTURE)
				.as("プレゼンテーション層は、インフラストラクチャ層に依存しない")
				.check(importedClasses);
	}

	@Test
	void presentationDoesNotDependOnInteractor() {
		noClasses().that().resideInAPackage(PRESENTATION)
				.should().dependOnClassesThat()
				.resideInAPackage(INTERACTOR)
				.as("プレゼンテーション層は、アプリケーション層のインタラクターに依存しない")
				.check(importedClasses);
	}

	@Test
	void presentationDoesNotDependOnDomainModel() {
		noClasses().that().resideInAPackage(PRESENTATION)
				.should().dependOnClassesThat()
				.resideInAnyPackage(DOMAIN_MODEL, DOMAIN_SERVICE, DOMAIN_REPOSITORY, DOMAIN_FACTORY)
				.as("プレゼンテーション層は、ドメイン層の model、service、repository、factory に依存しない")
				.check(importedClasses);
	}

	@Test
	void presentationDoesNotDependOnApplicationAdapter() {
		noClasses().that().resideInAPackage(PRESENTATION)
				.should().dependOnClassesThat()
				.resideInAPackage(APPLICATION_ADAPTER)
				.as("プレゼンテーション層は、アプリケーション層の Adapter に依存しない")
				.check(importedClasses);
	}

	@Test
	void onlyPresentationDependsOnOpenApi() {
		noClasses().that().resideOutsideOfPackage(PRESENTATION)
				.should().dependOnClassesThat()
				.resideInAPackage(OPEN_API)
				.as("プレゼンテーション層以外のクラスは、OpenAPI のアノテーション（io.swagger..）に依存しない")
				.check(importedClasses);
	}

	@Test
	void sharedDependsOnlyOnJavaStandardLibraryAndItself() {
		classes().that().resideInAPackage(SHARED)
				.should().onlyDependOnClassesThat()
				.resideInAnyPackage("java..", SHARED)
				.as("shared は、Java の標準ライブラリと shared 自身だけに依存する")
				.check(importedClasses);
	}

	@Test
	void adapterImplementationsResideInAdapterPackage() {
		classes().that().implement(Adapter.class).and().resideOutsideOfPackage(SHARED_ADAPTER)
				.should().resideInAPackage(ADAPTER)
				.as("shared の Adapter を実装するクラスは、各層の adapter パッケージに置く")
				.check(importedClasses);
	}

	@Test
	void onlyFactoryCreatesExpenseClaim() {
		constructors().that().areDeclaredIn(ExpenseClaim.class)
				.should().onlyBeCalled().byClassesThat().belongToAnyOf(ExpenseClaim.class, ExpenseClaimFactoryImpl.class)
				.as("ExpenseClaim のコンストラクタを呼び出すのは、ExpenseClaim と ExpenseClaimFactoryImpl だけである")
				.check(importedClasses);
	}
}
