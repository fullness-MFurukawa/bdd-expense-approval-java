package jp.co.fullness.expense.application.interactor;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import io.cucumber.spring.CucumberContextConfiguration;
import jp.co.fullness.expense.application.adapter.ClaimContentAdapter;
import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.config.DomainFactoryConfiguration;
import jp.co.fullness.expense.config.DomainServiceConfiguration;
import jp.co.fullness.expense.infrastructure.adapter.EmployeeEntityAdapter;
import jp.co.fullness.expense.infrastructure.adapter.ExpenseClaimEntityAdapter;
import jp.co.fullness.expense.infrastructure.repository.JpaEmployeeRepository;
import jp.co.fullness.expense.infrastructure.repository.JpaExpenseClaimRepository;
import jp.co.fullness.expense.steps.common.TestClock;

/**
 * インタラクターの結合テストで、JPA と H2、インタラクターの実行に必要な Bean を起動する設定。
 *
 * <p>起動するのは、JPA 用のクラス、Spring Data JPA のインターフェイス、リポジトリの実装と Adapter、Factory、ドメインサービス、
 * アプリケーション層の Adapter、インタラクターとその共通の部品、テスト用の時計（TestClock）だけとする。
 * プレゼンテーション層と、サンプルの社員の登録（SampleEmployeeLoader）は起動しない。
 * シナリオ全体のトランザクションは使用しない。インタラクターの @Transactional が、トランザクションの境界になる。
 */
@CucumberContextConfiguration
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({ JpaExpenseClaimRepository.class, JpaEmployeeRepository.class,
		ExpenseClaimEntityAdapter.class, EmployeeEntityAdapter.class, DomainFactoryConfiguration.class,
		DomainServiceConfiguration.class, ClaimContentAdapter.class, ExpenseClaimResultAdapter.class,
		TestClock.class, InteractorScenarioContext.class,
		OperatorFinder.class, ExpenseClaimFinder.class, OperatorRoleFinder.class,
		SubmitExpenseClaimInteractor.class, ApproveExpenseClaimInteractor.class,
		SendBackExpenseClaimInteractor.class, ResubmitExpenseClaimInteractor.class,
		FindExpenseClaimInteractor.class, WithdrawExpenseClaimInteractor.class,
		SettleExpenseClaimInteractor.class })
public class InteractorTestConfiguration {
}
