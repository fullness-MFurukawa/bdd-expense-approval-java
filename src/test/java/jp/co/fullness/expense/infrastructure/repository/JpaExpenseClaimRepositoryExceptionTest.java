package jp.co.fullness.expense.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimFactoryImpl;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseClaimSnapshot;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.infrastructure.adapter.ExpenseClaimEntityAdapter;
import jp.co.fullness.expense.shared.exception.InternalException;

/**
 * 経費申請のリポジトリの実装が、データベースへのアクセスの例外を InternalException に変換することを検証する（D-072）。
 */
class JpaExpenseClaimRepositoryExceptionTest {

	private final ExpenseClaimJpaRepository jpaRepository = mock(ExpenseClaimJpaRepository.class);
	private final JpaExpenseClaimRepository repository = new JpaExpenseClaimRepository(jpaRepository,
			new ExpenseClaimEntityAdapter(new ExpenseClaimFactoryImpl()));

	@Test
	void saveConvertsDataAccessExceptionToInternalException() {
		var cause = new DataIntegrityViolationException("insert into expense_claim ...");
		when(jpaRepository.saveAndFlush(any())).thenThrow(cause);

		assertThatThrownBy(() -> repository.save(claim()))
				.isInstanceOf(InternalException.class)
				.hasCause(cause);
	}

	@Test
	void findByIdConvertsDataAccessExceptionToInternalException() {
		var cause = new DataAccessResourceFailureException("select from expense_claim ...");
		when(jpaRepository.findById(any())).thenThrow(cause);

		assertThatThrownBy(() -> repository.findById(ExpenseClaimId.generate()))
				.isInstanceOf(InternalException.class)
				.hasCause(cause);
	}

	private static ExpenseClaim claim() {
		return new ExpenseClaimFactoryImpl().create(new ExpenseClaimSnapshot(
				ExpenseClaimId.generate(), new EmployeeId("E001"), ExpenseType.TRANSPORTATION,
				new Money(1000), LocalDate.of(2027, 9, 15), "交通費", true, ClaimStatus.PENDING_APPROVAL,
				new ApprovalRoute(List.of(ApproverRole.SUPERVISOR)), List.of()));
	}
}
