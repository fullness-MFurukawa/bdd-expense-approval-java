package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.infrastructure.repository.EmployeeJpaRepository;
import jp.co.fullness.expense.infrastructure.repository.ExpenseClaimJpaRepository;
import jp.co.fullness.expense.steps.api.TestClock;

/**
 * インタラクターの結合テストで、複数のインタラクターの .feature が使用する共通のステップ定義。
 *
 * <p>業務の規則は記述しない。前提の準備（今日の日付、社員の登録）と、登録されている経費申請の検証だけを行う。
 */
public class InteractorCommonSteps {

	/** 申請者 */
	static final EmployeeId APPLICANT_ID = new EmployeeId("E001");
	/** 申請者の上長 */
	static final EmployeeId SUPERVISOR_ID = new EmployeeId("E002");
	/** 申請者の部門長 */
	static final EmployeeId DEPARTMENT_HEAD_ID = new EmployeeId("E003");
	/** 経理部門の担当者 */
	static final EmployeeId ACCOUNTING_STAFF_ID = new EmployeeId("E004");
	/** 登録されていない社員 */
	static final EmployeeId UNREGISTERED_EMPLOYEE_ID = new EmployeeId("E999");

	private final InteractorScenarioContext context;
	private final TestClock clock;
	private final EmployeeRepository employeeRepository;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final EmployeeJpaRepository employeeJpaRepository;
	private final ExpenseClaimJpaRepository expenseClaimJpaRepository;

	public InteractorCommonSteps(InteractorScenarioContext context, TestClock clock,
			EmployeeRepository employeeRepository, ExpenseClaimRepository expenseClaimRepository,
			EmployeeJpaRepository employeeJpaRepository, ExpenseClaimJpaRepository expenseClaimJpaRepository) {
		this.context = context;
		this.clock = clock;
		this.employeeRepository = employeeRepository;
		this.expenseClaimRepository = expenseClaimRepository;
		this.employeeJpaRepository = employeeJpaRepository;
		this.expenseClaimJpaRepository = expenseClaimJpaRepository;
	}

	/**
	 * シナリオの開始の前に、経費申請と社員の表を空にする。
	 */
	@Before
	public void clearDatabase() {
		expenseClaimJpaRepository.deleteAll();
		employeeJpaRepository.deleteAll();
	}

	@前提("今日は {日付} である")
	public void todayIs(LocalDate today) {
		clock.setToday(today);
	}

	@前提("申請者と、申請者の上長、部門長、経理部門の担当者が登録されている")
	public void employeesAreRegistered() {
		employeeRepository.save(new Employee(APPLICANT_ID, SUPERVISOR_ID, DEPARTMENT_HEAD_ID, false));
		employeeRepository.save(new Employee(SUPERVISOR_ID, null, null, false));
		employeeRepository.save(new Employee(DEPARTMENT_HEAD_ID, null, null, false));
		employeeRepository.save(new Employee(ACCOUNTING_STAFF_ID, null, null, true));
	}

	@ならば("その操作は受け付けられない")
	public void operationIsNotAllowed() {
		assertThat(context.operationNotAllowed()).isNotNull();
	}

	@ならば("登録されている経費申請は{役割}の承認待ちである")
	public void registeredClaimIsPendingApprovalBy(ApproverRole role) {
		ExpenseClaim claim = registeredClaim();
		assertThat(claim.status()).isEqualTo(ClaimStatus.PENDING_APPROVAL);
		assertThat(claim.nextApprover()).contains(role);
	}

	@ならば("登録されている経費申請の承認ルートは {承認ルート} である")
	public void registeredClaimApprovalRouteIs(ApprovalRoute route) {
		assertThat(registeredClaim().approvalRoute()).isEqualTo(route);
	}

	/**
	 * 登録されている経費申請を、リポジトリから読み直す。
	 */
	private ExpenseClaim registeredClaim() {
		assertThat(context.claimId()).isNotNull();
		return expenseClaimRepository.findById(context.claimId()).orElseThrow();
	}
}
