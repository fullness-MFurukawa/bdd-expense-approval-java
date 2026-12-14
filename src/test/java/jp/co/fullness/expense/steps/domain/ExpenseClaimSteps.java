package jp.co.fullness.expense.steps.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Optional;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;
import jp.co.fullness.expense.domain.service.ApprovalRoutePolicy;
import jp.co.fullness.expense.domain.service.SubmissionPolicy;

/**
 * 経費申請のステップ定義（ドメイン層）。
 *
 * <p>業務の規則は記述しない。ドメイン層の呼び出しと、結果の検証だけを行う。
 */
public class ExpenseClaimSteps {

	/** 申請者 */
	private static final EmployeeId APPLICANT_ID = new EmployeeId("applicant");
	/** 申請者でない社員 */
	private static final EmployeeId OTHER_EMPLOYEE_ID = new EmployeeId("other-employee");
	/** シナリオに記述のない金額に与える値 */
	private static final Money DEFAULT_AMOUNT = new Money(1_000);
	/** シナリオに記述のない種別に与える値 */
	private static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;
	/** シナリオに記述のない摘要に与える値 */
	private static final String DEFAULT_DESCRIPTION = "業務のための経費";
	/** シナリオに記述のない領収書の有無に与える値 */
	private static final boolean DEFAULT_RECEIPT_ATTACHED = true;

	/** 申請の検証（D-058） */
	private final SubmissionPolicy submissionPolicy = new SubmissionPolicy();
	/** 承認ルートの決定（D-058） */
	private final ApprovalRoutePolicy approvalRoutePolicy = new ApprovalRoutePolicy();

	/** 今日の日付 */
	private LocalDate today;
	/** 経費申請 */
	private ExpenseClaim claim;
	/** 申請を受け付けなかった場合の例外 */
	private ClaimRejectedException claimRejected;
	/** 操作を受け付けなかった場合の例外 */
	private OperationNotAllowedException operationNotAllowed;

	@前提("今日は {日付} である")
	public void todayIs(LocalDate today) {
		this.today = today;
	}

	@前提("申請者が {金額} の {種別} を申請した")
	public void applicantSubmitted(Money amount, ExpenseType type) {
		submit(amount, type);
	}

	@もし("申請者が {金額} の {種別} を申請する")
	public void applicantSubmits(Money amount, ExpenseType type) {
		submit(amount, type);
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する")
	public void applicantSubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		try {
			claim = ExpenseClaim.submit(APPLICANT_ID, DEFAULT_TYPE, amount, incurredOn, DEFAULT_DESCRIPTION,
					receiptAttached, today, submissionPolicy, approvalRoutePolicy);
		} catch (ClaimRejectedException e) {
			claimRejected = e;
		}
	}

	@前提("申請者が {日付} に、発生日 {日付} で申請した")
	public void applicantSubmittedOn(LocalDate submittedOn, LocalDate incurredOn) {
		claim = ExpenseClaim.submit(APPLICANT_ID, DEFAULT_TYPE, DEFAULT_AMOUNT, incurredOn, DEFAULT_DESCRIPTION,
				DEFAULT_RECEIPT_ATTACHED, submittedOn, submissionPolicy, approvalRoutePolicy);
	}

	@前提("{役割}が経費申請を差し戻した")
	public void approverSentBack(ApproverRole role) {
		claim.sendBack(role);
	}

	@もし("{役割}が経費申請を差し戻す")
	public void approverSendsBack(ApproverRole role) {
		try {
			claim.sendBack(role);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@前提("申請者が {金額} の {種別} で再申請した")
	public void applicantResubmitted(Money amount, ExpenseType type) {
		resubmit(APPLICANT_ID, amount, type);
	}

	@もし("申請者が {金額} の {種別} で再申請する")
	public void applicantResubmits(Money amount, ExpenseType type) {
		try {
			resubmit(APPLICANT_ID, amount, type);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@もし("申請者でない社員が {金額} の {種別} で再申請する")
	public void nonApplicantResubmits(Money amount, ExpenseType type) {
		try {
			resubmit(OTHER_EMPLOYEE_ID, amount, type);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する")
	public void applicantResubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		try {
			claim.resubmit(APPLICANT_ID, DEFAULT_TYPE, amount, incurredOn, DEFAULT_DESCRIPTION, receiptAttached,
					today, submissionPolicy, approvalRoutePolicy);
		} catch (ClaimRejectedException e) {
			claimRejected = e;
		}
	}

	@前提("申請者が経費申請を取り下げた")
	public void applicantWithdrew() {
		claim.withdraw(APPLICANT_ID);
	}

	@もし("申請者が経費申請を取り下げる")
	public void applicantWithdraws() {
		try {
			claim.withdraw(APPLICANT_ID);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@もし("申請者でない社員が経費申請を取り下げる")
	public void nonApplicantWithdraws() {
		try {
			claim.withdraw(OTHER_EMPLOYEE_ID);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@前提("{役割}が経費申請を精算した")
	public void approverSettled(ApproverRole role) {
		claim.settle(role);
	}

	@もし("{役割}が経費申請を精算する")
	public void approverSettles(ApproverRole role) {
		try {
			claim.settle(role);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@前提("{役割}が経費申請を承認した")
	public void approverApproved(ApproverRole role) {
		claim.approve(role);
	}

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		try {
			claim.approve(role);
		} catch (OperationNotAllowedException e) {
			operationNotAllowed = e;
		}
	}

	@ならば("経費申請は承認済みになる")
	public void claimIsApproved() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.APPROVED);
	}

	@ならば("経費申請は{役割}の承認待ちになる")
	public void claimIsPendingApprovalBy(ApproverRole role) {
		assertPendingApprovalBy(role);
	}

	@ならば("承認ルートは {承認ルート} になる")
	public void approvalRouteIs(ApprovalRoute route) {
		assertThat(claim.approvalRoute()).isEqualTo(route);
	}

	@ならば("承認は受け付けられない")
	public void approvalIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("経費申請は{役割}の承認待ちのままである")
	public void claimRemainsPendingApprovalBy(ApproverRole role) {
		assertPendingApprovalBy(role);
	}

	@ならば("経費申請は承認済みのままである")
	public void claimRemainsApproved() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.APPROVED);
	}

	@ならば("申請は受け付けられる")
	public void submissionIsAccepted() {
		assertThat(claimRejected).isNull();
		assertThat(claim.status()).isEqualTo(ClaimStatus.PENDING_APPROVAL);
	}

	@ならば("申請は{受け付けない理由}ため受け付けられない")
	public void submissionIsRejectedBecause(RejectionReason reason) {
		assertThat(claimRejected).isNotNull();
		assertThat(claimRejected.reason()).isEqualTo(reason);
	}

	@ならば("{文面}と通知される")
	public void messageIsNotified(String message) {
		assertThat(claimRejected).isNotNull();
		assertThat(claimRejected.reason().message()).isEqualTo(message);
	}

	@ならば("経費申請は差戻しになる")
	public void claimIsReturned() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.RETURNED);
	}

	@ならば("差戻しは受け付けられない")
	public void sendBackIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("経費申請は差戻しのままである")
	public void claimRemainsReturned() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.RETURNED);
	}

	@ならば("再申請は受け付けられない")
	public void resubmissionIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("再申請は受け付けられる")
	public void resubmissionIsAccepted() {
		assertThat(claimRejected).isNull();
		assertPendingApprovalBy(ApproverRole.SUPERVISOR);
	}

	@ならば("再申請は{受け付けない理由}ため受け付けられない")
	public void resubmissionIsRejectedBecause(RejectionReason reason) {
		assertThat(claimRejected).isNotNull();
		assertThat(claimRejected.reason()).isEqualTo(reason);
		assertThat(claim.status()).isEqualTo(ClaimStatus.RETURNED);
	}

	@ならば("経費申請は取下げ済みになる")
	public void claimIsWithdrawn() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.WITHDRAWN);
	}

	@ならば("取り下げは受け付けられない")
	public void withdrawalIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("経費申請は取下げ済みのままである")
	public void claimRemainsWithdrawn() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.WITHDRAWN);
	}

	@ならば("経費申請は精算済みになる")
	public void claimIsSettled() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.SETTLED);
	}

	@ならば("精算は受け付けられない")
	public void settlementIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	@ならば("経費申請は精算済みのままである")
	public void claimRemainsSettled() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.SETTLED);
	}

	@ならば("その操作は受け付けられない")
	public void operationIsNotAllowed() {
		assertThat(operationNotAllowed).isNotNull();
	}

	private void resubmit(EmployeeId operatorId, Money amount, ExpenseType type) {
		// シナリオに記述のない発生日には、再申請が受け付けられる値として今日の日付を与える
		claim.resubmit(operatorId, type, amount, today, DEFAULT_DESCRIPTION, DEFAULT_RECEIPT_ATTACHED, today,
				submissionPolicy, approvalRoutePolicy);
	}

	private void submit(Money amount, ExpenseType type) {
		// シナリオに記述のない発生日には、申請が受け付けられる値として今日の日付を与える
		claim = ExpenseClaim.submit(APPLICANT_ID, type, amount, today, DEFAULT_DESCRIPTION,
				DEFAULT_RECEIPT_ATTACHED, today, submissionPolicy, approvalRoutePolicy);
	}

	private void assertPendingApprovalBy(ApproverRole role) {
		assertThat(claim.status()).isEqualTo(ClaimStatus.PENDING_APPROVAL);
		assertThat(claim.nextApprover()).isEqualTo(Optional.of(role));
	}
}
