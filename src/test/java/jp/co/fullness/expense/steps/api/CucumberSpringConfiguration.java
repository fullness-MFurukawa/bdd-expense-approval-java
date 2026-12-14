package jp.co.fullness.expense.steps.api;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;

import io.cucumber.spring.CucumberContextConfiguration;

/**
 * 申請 API に対して .feature を実行する際に、Spring Boot を空いているポートで起動する（D-052）。
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestClock.class)
public class CucumberSpringConfiguration {
}
