package jp.co.fullness.expense.infrastructure.repository;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import io.cucumber.spring.CucumberContextConfiguration;
import jp.co.fullness.expense.config.DomainFactoryConfiguration;
import jp.co.fullness.expense.infrastructure.adapter.EmployeeEntityAdapter;
import jp.co.fullness.expense.infrastructure.adapter.ExpenseClaimEntityAdapter;

/**
 * リポジトリの実装の結合テストで、JPA と H2 を起動する設定。
 *
 * <p>起動するのは、JPA 用のクラス、Spring Data JPA のインターフェイス、経費申請と社員のリポジトリの実装と Adapter、Factory だけとする。
 * シナリオ全体のトランザクションは使用しない。保存と取得は、それぞれ別のトランザクションで実行され、
 * 取得はデータベースから読み直した内容を返す。
 */
@CucumberContextConfiguration
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({ JpaExpenseClaimRepository.class, JpaEmployeeRepository.class, ExpenseClaimEntityAdapter.class,
		EmployeeEntityAdapter.class, DomainFactoryConfiguration.class })
public class RepositoryTestConfiguration {
}
