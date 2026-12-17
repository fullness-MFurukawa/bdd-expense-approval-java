package jp.co.fullness.expense.presentation.controller;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/**
 * ExpenseClaimController の結合テストのテストドライバ。
 * features/presentation/controller/ExpenseClaimController.feature だけを実行する。
 *
 * <p>ステップ定義は ExpenseClaimControllerTestSteps に記述する。
 * アプリケーションの全体と MockMvc は、ControllerTestConfiguration が起動する。
 */
@Suite
@IncludeEngines("cucumber")
@SelectFile("features/presentation/controller/ExpenseClaimController.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.expense.presentation.controller,jp.co.fullness.expense.steps.common")
@ConfigurationParameter(key = OBJECT_FACTORY_PROPERTY_NAME, value = "io.cucumber.spring.SpringFactory")
public class ExpenseClaimControllerTest {
}
