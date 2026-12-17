package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimFactoryImpl;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseClaimSnapshot;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.domain.service.ApproverRoleResolver;
import jp.co.fullness.expense.shared.exception.InternalException;

/**
 * 経費申請の申請者が登録されていない場合に、InternalException を送出することを検証する（D-064、D-072）。
 */
class OperatorRoleFinderTest {

	private static final EmployeeId OPERATOR = new EmployeeId("E002");
	private static final EmployeeId APPLICANT = new EmployeeId("E001");

	private final EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
	private final OperatorRoleFinder operatorRoleFinder = new OperatorRoleFinder(
			new OperatorFinder(employeeRepository), employeeRepository, new ApproverRoleResolver());

	@Test
	void throwsInternalExceptionWhenApplicantIsNotRegistered() {
		when(employeeRepository.findById(OPERATOR)).thenReturn(Optional.of(new Employee(OPERATOR, null, null, false)));
		when(employeeRepository.findById(APPLICANT)).thenReturn(Optional.empty());

		ExpenseClaim claim = new ExpenseClaimFactoryImpl().create(new ExpenseClaimSnapshot(
				ExpenseClaimId.generate(), APPLICANT, ExpenseType.TRANSPORTATION,
				new Money(1000), LocalDate.of(2027, 9, 15), "交通費", true, ClaimStatus.PENDING_APPROVAL,
				new ApprovalRoute(List.of(ApproverRole.SUPERVISOR)), List.of()));

		assertThatThrownBy(() -> operatorRoleFinder.find(claim, OPERATOR))
				.isInstanceOf(InternalException.class);
	}
}
