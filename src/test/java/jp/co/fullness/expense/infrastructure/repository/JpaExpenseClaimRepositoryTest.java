package jp.co.fullness.expense.infrastructure.repository;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/**
 * JpaExpenseClaimRepository の結合テストのテストドライバ。
 * features/infrastructure/repository/JpaExpenseClaimRepository.feature だけを実行する。
 *
 * <p>ステップ定義は JpaExpenseClaimRepositoryTestSteps に記述する。
 * JPA と H2 は、RepositoryTestConfiguration が起動する。
 */
@Suite
@IncludeEngines("cucumber")
@SelectFile("features/infrastructure/repository/JpaExpenseClaimRepository.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.expense.infrastructure.repository,jp.co.fullness.expense.steps.common")
@ConfigurationParameter(key = OBJECT_FACTORY_PROPERTY_NAME, value = "io.cucumber.spring.SpringFactory")
public class JpaExpenseClaimRepositoryTest {
}
