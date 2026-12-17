package jp.co.fullness.expense.application.interactor;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/**
 * WithdrawExpenseClaimInteractor の結合テストのテストドライバ。
 * features/application/interactor/WithdrawExpenseClaimInteractor.feature だけを実行する。
 *
 * <p>ステップ定義は WithdrawExpenseClaimInteractorTestSteps と、共通のステップ定義の InteractorCommonSteps に記述する。
 * JPA と H2、インタラクターの実行に必要な Bean は、InteractorTestConfiguration が起動する。
 */
@Suite
@IncludeEngines("cucumber")
@SelectFile("features/application/interactor/WithdrawExpenseClaimInteractor.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.expense.application.interactor,jp.co.fullness.expense.steps.common")
@ConfigurationParameter(key = OBJECT_FACTORY_PROPERTY_NAME, value = "io.cucumber.spring.SpringFactory")
public class WithdrawExpenseClaimInteractorTest {
}
