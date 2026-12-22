package jp.co.fullness.expense.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.service.ApprovalRoutePolicy;
import jp.co.fullness.expense.domain.service.SubmissionPolicy;
import jp.co.fullness.expense.steps.common.StepValueConverter;
import jp.co.fullness.expense.steps.unit.ScenarioContext;

/**
 * ExpenseClaim の単体テストのステップ定義（features/domain/model/ExpenseClaim.feature）。
 *
 * <p>業務の規則は記述しない。ExpenseClaim の呼び出しと、結果の検証だけを行う。
 * 申請の検証と承認ルートの決定は、ExpenseClaim が担当しないため、テストダブルに替える。
 * 申請と再申請の後の承認ルートは ScenarioContext に設定し、共通ステップ（steps.unit）で検証する。
 * 前提の経費申請は、Factory（ExpenseClaimFactoryImpl）で、状態、承認ルート、承認の記録を指定して作成する（D-094）。
 */
public class ExpenseClaimTestSteps {

	/** 申請者 */
	private static final EmployeeId APPLICANT_ID = new EmployeeId("applicant");
	/** 申請者でない社員 */
	private static final EmployeeId OTHER_EMPLOYEE_ID = new EmployeeId("other-employee");
	/** 前提で作成する経費申請の既定の金額 */
	private static final Money DEFAULT_AMOUNT = new Money(20_000);
	/** 前提で作成する経費申請の既定の種別 */
	private static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;
	/** 「状態が 〜 の経費申請がある」で作成する経費申請の承認ルート */
	private static final ApprovalRoute DEFAULT_APPROVAL_ROUTE = new ApprovalRoute(
			List.of(ApproverRole.SUPERVISOR, ApproverRole.DEPARTMENT_HEAD));
	/** シナリオに記述のない発生日に与える値 */
	private static final LocalDate INCURRED_ON = LocalDate.of(2027, 9, 10);
	/** シナリオに記述のない申請日に与える値 */
	private static final LocalDate SUBMITTED_ON = LocalDate.of(2027, 9, 15);
	/** シナリオに記述のない摘要に与える値 */
	private static final String DESCRIPTION = "業務のための経費";
	/** シナリオに記述のない領収書の有無に与える値 */
	private static final boolean RECEIPT_ATTACHED = true;

	private final ScenarioContext context;

	/** 前提の経費申請を組み立てる Factory */
	private final ExpenseClaimFactoryImpl factory = new ExpenseClaimFactoryImpl();

	/** 申請の検証が受け付けない理由。null なら申請を受け付ける */
	private RejectionReason rejectionReason;
	/** 承認ルートの決定の結果。null のまま決定を求められた場合は、テストを失敗させる */
	private ApprovalRoute decidedApprovalRoute;

	/** 申請の検証のテストダブル */
	private final SubmissionPolicy submissionPolicy = new SubmissionPolicy() {
		@Override
		public void validate(Money amount, LocalDate incurredOn, boolean receiptAttached, LocalDate submittedOn) {
			if (rejectionReason != null) {
				throw new ClaimRejectedException(rejectionReason);
			}
		}
	};

	/** 承認ルートの決定のテストダブル */
	private final ApprovalRoutePolicy approvalRoutePolicy = new ApprovalRoutePolicy() {
		@Override
		public ApprovalRoute decide(ExpenseType type, Money amount) {
			if (decidedApprovalRoute == null) {
				throw new IllegalStateException("承認ルートの決定の結果が、前提で与えられていない");
			}
			return decidedApprovalRoute;
		}
	};

	/** 経費申請 */
	private ExpenseClaim claim;
	/** 操作を受け付けなかった場合の例外 */
	private OperationNotAllowedException operationNotAllowed;

	public ExpenseClaimTestSteps(ScenarioContext context) {
		this.context = context;
	}

	// ── 前提 ──

	@前提("承認ルートが {承認ルート} の経費申請がある")
	public void claimWithApprovalRouteExists(ApprovalRoute approvalRoute) {
		claim = factory.create(new ExpenseClaimSnapshot(
				ExpenseClaimId.generate(), APPLICANT_ID, DEFAULT_TYPE, DEFAULT_AMOUNT,
				INCURRED_ON, DESCRIPTION, RECEIPT_ATTACHED, ClaimStatus.PENDING_APPROVAL, approvalRoute, List.of()));
	}

	@前提("状態が {状態} の経費申請がある")
	public void claimWithStatusExists(ClaimStatus status) {
		claim = factory.create(new ExpenseClaimSnapshot(
				ExpenseClaimId.generate(), APPLICANT_ID, DEFAULT_TYPE, DEFAULT_AMOUNT,
				INCURRED_ON, DESCRIPTION, RECEIPT_ATTACHED, status, DEFAULT_APPROVAL_ROUTE,
				approvedRolesConsistentWith(status)));
	}

	@前提("承認の記録は {承認の記録} である")
	public void approvedRolesAre(List<ApproverRole> approvedRoles) {
		claim = factory.create(new ExpenseClaimSnapshot(
				claim.id(), claim.applicantId(), claim.type(), claim.amount(),
				claim.incurredOn(), claim.description(), claim.receiptAttached(), claim.status(),
				claim.approvalRoute(), approvedRoles));
	}

	@前提("経費申請の状態は {状態} である")
	public void claimStatusIs(ClaimStatus status) {
		claim = factory.create(new ExpenseClaimSnapshot(
				claim.id(), claim.applicantId(), claim.type(), claim.amount(),
				claim.incurredOn(), claim.description(), claim.receiptAttached(), status,
				claim.approvalRoute(), claim.approvedRoles()));
	}

	@前提("経費申請の内容は {金額} の {種別} である")
	public void claimContentIs(Money amount, ExpenseType type) {
		claim = factory.create(new ExpenseClaimSnapshot(
				claim.id(), claim.applicantId(), type, amount,
				claim.incurredOn(), claim.description(), claim.receiptAttached(), claim.status(),
				claim.approvalRoute(), claim.approvedRoles()));
	}

	@前提("経費申請の内容は、次のとおりである:")
	public void claimContentIsAsFollows(DataTable table) {
		Map<String, String> values = table.asMap();
		claim = factory.create(new ExpenseClaimSnapshot(
				claim.id(), claim.applicantId(),
				StepValueConverter.expenseType(values.get("種別")),
				StepValueConverter.money(values.get("金額")),
				StepValueConverter.date(values.get("発生日")),
				values.get("摘要"),
				StepValueConverter.receiptAttached(values.get("領収書")),
				claim.status(), claim.approvalRoute(), claim.approvedRoles()));
	}

	@前提("承認ルートの決定の結果は {承認ルート} である")
	public void decidedApprovalRouteIs(ApprovalRoute approvalRoute) {
		decidedApprovalRoute = approvalRoute;
	}

	@前提("申請の検証は{受け付けない理由}ため受け付けない")
	public void submissionPolicyRejectsBecause(RejectionReason reason) {
		rejectionReason = reason;
	}

	/**
	 * 申請者として再申請する。前提の操作のため、受け付けられなかった場合はテストを失敗させる。
	 */
	@前提("申請者が {金額} の {種別} で再申請した")
	public void applicantResubmitted(Money amount, ExpenseType type) {
		claim.resubmit(APPLICANT_ID, type, amount, INCURRED_ON, DESCRIPTION, RECEIPT_ATTACHED, SUBMITTED_ON,
				submissionPolicy, approvalRoutePolicy);
	}

	/**
	 * 差し戻す。前提の操作のため、受け付けられなかった場合はテストを失敗させる。
	 */
	@前提("{役割}が経費申請を差し戻した")
	public void approverSentBack(ApproverRole role) {
		claim.sendBack(role);
	}

	// ── もし ──

	@もし("申請者が {金額} の {種別} を申請する")
	public void applicantSubmits(Money amount, ExpenseType type) {
		submit(type, amount, INCURRED_ON, DESCRIPTION, RECEIPT_ATTACHED);
	}

	@もし("申請者が次の内容で申請する:")
	public void applicantSubmitsWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		submit(StepValueConverter.expenseType(values.get("種別")),
				StepValueConverter.money(values.get("金額")),
				StepValueConverter.date(values.get("発生日")),
				values.get("摘要"),
				StepValueConverter.receiptAttached(values.get("領収書")));
	}

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		perform(() -> claim.approve(role));
	}

	@もし("{役割}が経費申請を差し戻す")
	public void approverSendsBack(ApproverRole role) {
		perform(() -> claim.sendBack(role));
	}

	@もし("申請者が {金額} の {種別} で再申請する")
	public void applicantResubmits(Money amount, ExpenseType type) {
		resubmit(APPLICANT_ID, type, amount, INCURRED_ON, DESCRIPTION, RECEIPT_ATTACHED);
	}

	@もし("申請者が次の内容で再申請する:")
	public void applicantResubmitsWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		resubmit(APPLICANT_ID,
				StepValueConverter.expenseType(values.get("種別")),
				StepValueConverter.money(values.get("金額")),
				StepValueConverter.date(values.get("発生日")),
				values.get("摘要"),
				StepValueConverter.receiptAttached(values.get("領収書")));
	}

	@もし("申請者でない社員が {金額} の {種別} で再申請する")
	public void nonApplicantResubmits(Money amount, ExpenseType type) {
		resubmit(OTHER_EMPLOYEE_ID, type, amount, INCURRED_ON, DESCRIPTION, RECEIPT_ATTACHED);
	}

	@もし("申請者が経費申請を取り下げる")
	public void applicantWithdraws() {
		perform(() -> claim.withdraw(APPLICANT_ID));
	}

	@もし("申請者でない社員が経費申請を取り下げる")
	public void nonApplicantWithdraws() {
		perform(() -> claim.withdraw(OTHER_EMPLOYEE_ID));
	}

	@もし("{役割}が経費申請を精算する")
	public void approverSettles(ApproverRole role) {
		perform(() -> claim.settle(role));
	}

	// ── ならば ──

	@ならば("経費申請は{役割}の承認待ちになる")
	public void claimIsPendingApprovalBy(ApproverRole role) {
		assertPendingApprovalBy(role);
	}

	@ならば("経費申請は{役割}の承認待ちのままである")
	public void claimRemainsPendingApprovalBy(ApproverRole role) {
		assertPendingApprovalBy(role);
	}

	@ならば("経費申請は{状態}になる")
	public void claimBecomes(ClaimStatus status) {
		assertThat(claim.status()).isEqualTo(status);
	}

	@ならば("経費申請は{状態}のままである")
	public void claimRemains(ClaimStatus status) {
		assertThat(claim.status()).isEqualTo(status);
	}

	@ならば("承認の記録は {承認の記録} になる")
	public void approvedRolesBecome(List<ApproverRole> approvedRoles) {
		assertThat(claim.approvedRoles()).isEqualTo(approvedRoles);
	}

	@ならば("承認の記録は {承認の記録} のままである")
	public void approvedRolesRemain(List<ApproverRole> approvedRoles) {
		assertThat(claim.approvedRoles()).isEqualTo(approvedRoles);
	}

	@ならば("経費申請の内容は {金額} の {種別} になる")
	public void claimContentBecomes(Money amount, ExpenseType type) {
		assertContent(amount, type);
	}

	@ならば("経費申請の内容は {金額} の {種別} のままである")
	public void claimContentRemains(Money amount, ExpenseType type) {
		assertContent(amount, type);
	}

	@ならば("経費申請の内容は、次のとおりになる:")
	public void claimContentBecomesAsFollows(DataTable table) {
		Map<String, String> expected = table.asMap();
		assertThat(claim.type()).isEqualTo(StepValueConverter.expenseType(expected.get("種別")));
		assertThat(claim.amount()).isEqualTo(StepValueConverter.money(expected.get("金額")));
		assertThat(claim.incurredOn()).isEqualTo(StepValueConverter.date(expected.get("発生日")));
		assertThat(claim.description()).isEqualTo(expected.get("摘要"));
		assertThat(claim.receiptAttached()).isEqualTo(StepValueConverter.receiptAttached(expected.get("領収書")));
	}

	@ならば("承認は受け付けられない")
	public void approvalIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("差戻しは受け付けられない")
	public void sendBackIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("再申請は受け付けられない")
	public void resubmissionIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("取り下げは受け付けられない")
	public void withdrawalIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("精算は受け付けられない")
	public void settlementIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("再申請は{受け付けない理由}ため受け付けられない")
	public void resubmissionIsRejectedBecause(RejectionReason reason) {
		assertThat(context.claimRejected()).isNotNull();
		assertThat(context.claimRejected().reason()).isEqualTo(reason);
	}

	// ── 補助 ──

	/**
	 * 状態と整合する承認の記録を返す。承認済みと精算済みでは承認ルートのすべての役割、それ以外では、なし。
	 */
	private static List<ApproverRole> approvedRolesConsistentWith(ClaimStatus status) {
		return switch (status) {
			case APPROVED, SETTLED -> DEFAULT_APPROVAL_ROUTE.roles();
			case PENDING_APPROVAL, RETURNED, WITHDRAWN -> List.of();
		};
	}

	private void submit(ExpenseType type, Money amount, LocalDate incurredOn, String description,
			boolean receiptAttached) {
		try {
			claim = ExpenseClaim.submit(APPLICANT_ID, type, amount, incurredOn, description, receiptAttached,
					SUBMITTED_ON, submissionPolicy, approvalRoutePolicy);
			context.setApprovalRoute(claim.approvalRoute());
		} catch (ClaimRejectedException e) {
			context.setClaimRejected(e);
		}
	}

	private void resubmit(EmployeeId operatorId, ExpenseType type, Money amount, LocalDate incurredOn,
			String description, boolean receiptAttached) {
		try {
			claim.resubmit(operatorId, type, amount, incurredOn, description, receiptAttached, SUBMITTED_ON,
					submissionPolicy, approvalRoutePolicy);
			context.setApprovalRoute(claim.approvalRoute());
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		} catch (ClaimRejectedException e) {
			context.setClaimRejected(e);
		}
	}

	private void perform(Runnable operation) {
		try {
			operation.run();
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	private void assertPendingApprovalBy(ApproverRole role) {
		assertThat(claim.status()).isEqualTo(ClaimStatus.PENDING_APPROVAL);
		assertThat(claim.nextApprover()).isEqualTo(Optional.of(role));
	}

	private void assertContent(Money amount, ExpenseType type) {
		assertThat(claim.amount()).isEqualTo(amount);
		assertThat(claim.type()).isEqualTo(type);
	}
}
