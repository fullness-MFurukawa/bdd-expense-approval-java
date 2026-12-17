package jp.co.fullness.expense;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.ExcludeTags;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

/**
 * 申請 API に対して .feature を実行する（D-052）。単体テストのシナリオ（@unit）と、結合テストのシナリオ（@integration）は、実行の対象から除外する。
 *
 * <p>テストの依存に PicoContainer の ObjectFactory も含まれるため、Spring の ObjectFactory を明示する。
 */
@Suite
@IncludeEngines("cucumber")
@SelectDirectories("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.expense.steps.api,jp.co.fullness.expense.steps.common")
@ExcludeTags({"unit", "integration"})
@ConfigurationParameter(key = OBJECT_FACTORY_PROPERTY_NAME, value = "io.cucumber.spring.SpringFactory")
public class ApiCucumberTest {
}
