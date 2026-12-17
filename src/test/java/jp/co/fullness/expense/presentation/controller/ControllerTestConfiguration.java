package jp.co.fullness.expense.presentation.controller;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

import io.cucumber.spring.CucumberContextConfiguration;
import jp.co.fullness.expense.steps.common.TestClock;

/**
 * コントローラの結合テストで、アプリケーションの全体を起動し、MockMvc を使用できるようにする設定。
 *
 * <p>サーバーは起動しない（webEnvironment は MOCK）。今日の日付は、TestClock で設定する。
 * サンプルの社員の登録（SampleEmployeeLoader）は起動の際に動くが、各シナリオの開始の前に表を空にするため、
 * シナリオの結果には影響しない。シナリオ全体のトランザクションは使用しない。
 */
@CucumberContextConfiguration
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestClock.class)
public class ControllerTestConfiguration {
}
