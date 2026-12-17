package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.ClaimContent;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.infrastructure.repository.EmployeeJpaRepository;
import jp.co.fullness.expense.infrastructure.repository.ExpenseClaimJpaRepository;
import jp.co.fullness.expense.steps.common.TestClock;
import jp.co.fullness.expense.steps.common.ParameterTypes;

/**
 * インタラクターの結合テストで、複数のインタラクターの .feature が使用する共通のステップ定義。
 *
 * <p>業務の規則は記述しない。前提の準備（今日の日付、社員の登録、ユースケースの実行による経費申請の作成）と、
 * 登録されている経費申請の検証だけを行う。前提のユースケースの実行では例外を捕まえず、前提の失敗としてシナリオを止める。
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
	/** 役割ごとの、その役割で操作する社員 */
	static final Map<ApproverRole, EmployeeId> OPERATORS = Map.of(
			ApproverRole.SUPERVISOR, SUPERVISOR_ID,
			ApproverRole.DEPARTMENT_HEAD, DEPARTMENT_HEAD_ID,
			ApproverRole.ACCOUNTING, ACCOUNTING_STAFF_ID);
	/** シナリオに記述しない摘要 */
	static final String DEFAULT_DESCRIPTION = "業務のための経費";
	/** 申請の日を指定する前提の申請の金額（承認ルートが上長だけの場合の代表値） */
	static final Money DEFAULT_AMOUNT = new Money(3000);
	/** 申請の日を指定する前提の申請の種別 */
	static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;

	/** 表の日付（「2027年9月15日」の形） */
	private static final Pattern DATE = Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日");
	/** 表の金額（「10,000円」の形） */
	private static final Pattern MONEY = Pattern.compile("(-?[\\d,]+)円");
	/** 表の値の変換に使用する、ステップ文のパラメータ型 */
	static final ParameterTypes PARAMETER_TYPES = new ParameterTypes();

	private final InteractorScenarioContext context;
	private final TestClock clock;
	private final EmployeeRepository employeeRepository;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final EmployeeJpaRepository employeeJpaRepository;
	private final ExpenseClaimJpaRepository expenseClaimJpaRepository;
	private final SubmitExpenseClaimUseCase submitUseCase;
	private final ApproveExpenseClaimUseCase approveUseCase;
	private final SendBackExpenseClaimUseCase sendBackUseCase;

	public InteractorCommonSteps(InteractorScenarioContext context, TestClock clock,
			EmployeeRepository employeeRepository, ExpenseClaimRepository expenseClaimRepository,
			EmployeeJpaRepository employeeJpaRepository, ExpenseClaimJpaRepository expenseClaimJpaRepository,
			SubmitExpenseClaimUseCase submitUseCase, ApproveExpenseClaimUseCase approveUseCase,
			SendBackExpenseClaimUseCase sendBackUseCase) {
		this.context = context;
		this.clock = clock;
		this.employeeRepository = employeeRepository;
		this.expenseClaimRepository = expenseClaimRepository;
		this.employeeJpaRepository = employeeJpaRepository;
		this.expenseClaimJpaRepository = expenseClaimJpaRepository;
		this.submitUseCase = submitUseCase;
		this.approveUseCase = approveUseCase;
		this.sendBackUseCase = sendBackUseCase;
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

	@前提("申請者が {金額} の {種別} を申請した")
	public void applicantSubmitted(Money amount, ExpenseType type) {
		ExpenseClaim claim = submitUseCase.execute(APPLICANT_ID,
				new ClaimContent(type, amount, LocalDate.now(clock), DEFAULT_DESCRIPTION, true));
		context.setClaimId(claim.id());
	}

	/**
	 * 時計をその日に設定して申請し、時計を元の今日に戻す。
	 */
	@前提("申請者が {日付} に、発生日 {日付} で申請した")
	public void applicantSubmittedOn(LocalDate submittedOn, LocalDate incurredOn) {
		LocalDate today = LocalDate.now(clock);
		clock.setToday(submittedOn);
		try {
			ExpenseClaim claim = submitUseCase.execute(APPLICANT_ID,
					new ClaimContent(DEFAULT_TYPE, DEFAULT_AMOUNT, incurredOn, DEFAULT_DESCRIPTION, true));
			context.setClaimId(claim.id());
		} finally {
			clock.setToday(today);
		}
	}

	@前提("申請者が次の内容で申請した:")
	public void applicantSubmittedWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		ExpenseClaim claim = submitUseCase.execute(APPLICANT_ID, new ClaimContent(
				PARAMETER_TYPES.expenseType(values.get("種別")),
				money(values.get("金額")),
				date(values.get("発生日")),
				values.get("摘要"),
				PARAMETER_TYPES.receiptAttached(values.get("領収書"))));
		context.setClaimId(claim.id());
	}

	@前提("{役割}が経費申請を承認した")
	public void approverApproved(ApproverRole role) {
		approveUseCase.execute(context.claimId(), OPERATORS.get(role));
	}

	@前提("{役割}が経費申請を差し戻した")
	public void approverSentBack(ApproverRole role) {
		sendBackUseCase.execute(context.claimId(), OPERATORS.get(role));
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

	@ならば("登録されている経費申請は承認済みである")
	public void registeredClaimIsApproved() {
		assertThat(registeredClaim().status()).isEqualTo(ClaimStatus.APPROVED);
	}

	@ならば("登録されている経費申請は差戻しである")
	public void registeredClaimIsReturned() {
		assertThat(registeredClaim().status()).isEqualTo(ClaimStatus.RETURNED);
	}

	@ならば("登録されている経費申請は取下げ済みである")
	public void registeredClaimIsWithdrawn() {
		assertThat(registeredClaim().status()).isEqualTo(ClaimStatus.WITHDRAWN);
	}

	@ならば("登録されている経費申請は精算済みである")
	public void registeredClaimIsSettled() {
		assertThat(registeredClaim().status()).isEqualTo(ClaimStatus.SETTLED);
	}

	/**
	 * 操作の前の承認の記録に、その役割を加えたものと一致することを確かめる。
	 */
	@ならば("登録されている経費申請の承認の記録に、{役割}の承認が加わる")
	public void approvalIsRecordedFor(ApproverRole role) {
		List<ApproverRole> expected = new ArrayList<>(context.claimBefore().approvedRoles());
		expected.add(role);
		assertThat(registeredClaim().approvedRoles()).containsExactlyElementsOf(expected);
	}

	/**
	 * 操作の前に読み直した経費申請と、すべての項目が同じであることを確かめる。
	 */
	@ならば("登録されている経費申請は変わらない")
	public void registeredClaimIsUnchanged() {
		ExpenseClaim before = context.claimBefore();
		ExpenseClaim after = registeredClaim();
		assertThat(after.id()).isEqualTo(before.id());
		assertThat(after.applicantId()).isEqualTo(before.applicantId());
		assertThat(after.type()).isEqualTo(before.type());
		assertThat(after.amount()).isEqualTo(before.amount());
		assertThat(after.incurredOn()).isEqualTo(before.incurredOn());
		assertThat(after.description()).isEqualTo(before.description());
		assertThat(after.receiptAttached()).isEqualTo(before.receiptAttached());
		assertThat(after.status()).isEqualTo(before.status());
		assertThat(after.approvalRoute()).isEqualTo(before.approvalRoute());
		assertThat(after.approvedRoles()).containsExactlyElementsOf(before.approvedRoles());
	}

	@ならば("経費申請が存在しないことが通知される")
	public void claimNotFoundIsNotified() {
		assertThat(context.claimNotFound()).isNotNull();
	}

	@ならば("登録されている経費申請の承認ルートは {承認ルート} である")
	public void registeredClaimApprovalRouteIs(ApprovalRoute route) {
		assertThat(registeredClaim().approvalRoute()).isEqualTo(route);
	}

	/**
	 * 表の「2027年9月15日」の形の日付を変換する。
	 */
	static LocalDate date(String value) {
		Matcher m = DATE.matcher(value);
		if (!m.matches()) {
			throw new IllegalArgumentException("日付の形式が正しくない: " + value);
		}
		return PARAMETER_TYPES.date(m.group(1), m.group(2), m.group(3));
	}

	/**
	 * 表の「10,000円」の形の金額を変換する。
	 */
	static Money money(String value) {
		Matcher m = MONEY.matcher(value);
		if (!m.matches()) {
			throw new IllegalArgumentException("金額の形式が正しくない: " + value);
		}
		return PARAMETER_TYPES.money(m.group(1));
	}

	/**
	 * 登録されている経費申請を、リポジトリから読み直す。
	 */
	private ExpenseClaim registeredClaim() {
		assertThat(context.claimId()).isNotNull();
		return expenseClaimRepository.findById(context.claimId()).orElseThrow();
	}
}
