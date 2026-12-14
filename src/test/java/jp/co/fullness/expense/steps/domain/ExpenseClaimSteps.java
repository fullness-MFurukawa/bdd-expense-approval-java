package jp.co.fullness.expense.steps.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Optional;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 経費申請のステップ定義（ドメイン層）。
 *
 * <p>業務の規則は記述しない。ドメイン層の呼び出しと、結果の検証だけを行う。
 */
public class ExpenseClaimSteps {

	/** 申請者 */
	private static final EmployeeId APPLICANT_ID = new EmployeeId("applicant");
	/** シナリオに記述のない摘要に与える値 */
	private static final String DEFAULT_DESCRIPTION = "業務のための経費";
	/** シナリオに記述のない領収書の有無に与える値 */
	private static final boolean DEFAULT_RECEIPT_ATTACHED = true;

	/** 今日の日付 */
	private LocalDate today;
	/** 経費申請 */
	private ExpenseClaim claim;

	@前提("今日は {日付} である")
	public void todayIs(LocalDate today) {
		this.today = today;
	}

	@前提("申請者が {金額} の {種別} を申請した")
	public void applicantSubmitted(Money amount, ExpenseType type) {
		// シナリオに記述のない発生日には、申請が受け付けられる値として今日の日付を与える
		claim = ExpenseClaim.submit(APPLICANT_ID, type, amount, today, DEFAULT_DESCRIPTION,
				DEFAULT_RECEIPT_ATTACHED, today);
	}

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		claim.approve(role);
	}

	@ならば("経費申請は承認済みになる")
	public void claimIsApproved() {
		assertThat(claim.status()).isEqualTo(ClaimStatus.APPROVED);
	}

	@ならば("経費申請は{役割}の承認待ちになる")
	public void claimIsPendingApprovalBy(ApproverRole role) {
		assertThat(claim.status()).isEqualTo(ClaimStatus.PENDING_APPROVAL);
		assertThat(claim.nextApprover()).isEqualTo(Optional.of(role));
	}
}
