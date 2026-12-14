package jp.co.fullness.expense;

import static io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.OBJECT_FACTORY_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectDirectories;
import org.junit.platform.suite.api.Suite;

/**
 * ドメイン層に対して .feature を実行する。社員の区別が必要なシナリオ（@api）は除外する。
 *
 * <p>ステップ定義は Spring を使用しないため、Cucumber の既定のオブジェクトファクトリを指定する（D-052）。
 */
@Suite
@IncludeEngines("cucumber")
@SelectDirectories("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.expense.steps.domain,jp.co.fullness.expense.steps.common")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @api")
@ConfigurationParameter(key = OBJECT_FACTORY_PROPERTY_NAME, value = "io.cucumber.core.backend.DefaultObjectFactory")
public class DomainCucumberTest {
}
