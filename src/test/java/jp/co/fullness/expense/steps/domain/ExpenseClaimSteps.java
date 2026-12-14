package jp.co.fullness.expense.steps.domain;

import java.time.LocalDate;

import io.cucumber.java.PendingException;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 経費申請のステップ定義（ドメイン層）。
 *
 * <p>業務の規則は記述しない。ドメイン層の呼び出しと、結果の検証だけを行う。
 */
public class ExpenseClaimSteps {

	@前提("今日は {日付} である")
	public void todayIs(LocalDate today) {
		throw new PendingException();
	}

	@前提("申請者が {金額} の {種別} を申請した")
	public void applicantSubmitted(Money amount, ExpenseType type) {
		throw new PendingException();
	}

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		throw new PendingException();
	}

	@ならば("経費申請は承認済みになる")
	public void claimIsApproved() {
		throw new PendingException();
	}

	@ならば("経費申請は{役割}の承認待ちになる")
	public void claimIsPendingApprovalBy(ApproverRole role) {
		throw new PendingException();
	}
}
