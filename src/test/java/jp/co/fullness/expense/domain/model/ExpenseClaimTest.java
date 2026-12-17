package jp.co.fullness.expense.domain.model;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectFile;
import org.junit.platform.suite.api.Suite;

/**
 * ExpenseClaim の単体テストのテストドライバ。features/domain/model/ExpenseClaim.feature だけを実行する。
 *
 * <p>ステップ定義は ExpenseClaimTestSteps と、共通ステップ（steps.unit）に記述する。
 * ステップ定義のクラスの間の状態の共有には、PicoContainer を使用する。
 */
@Suite
@IncludeEngines("cucumber")
@SelectFile("features/domain/model/ExpenseClaim.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.expense.domain.model,jp.co.fullness.expense.steps.unit,jp.co.fullness.expense.steps.common")
@ConfigurationParameter(key = OBJECT_FACTORY_PROPERTY_NAME, value = "io.cucumber.picocontainer.PicoFactory")
public class ExpenseClaimTest {
}
