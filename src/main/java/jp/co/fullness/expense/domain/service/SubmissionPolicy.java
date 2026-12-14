package jp.co.fullness.expense.domain.service;

import java.time.LocalDate;

import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 申請の検証。申請と再申請の内容を、定められた順序で検証する。
 *
 * <p>規則は、対応するシナリオが .feature に存在するものだけを実装する（D-022）。
 */
public class SubmissionPolicy {

	/**
	 * 申請の内容を検証する。
	 *
	 * <p>REQ-1-E1 から REQ-1-E4 の規則は、段階5でシナリオと一緒に実装する。
	 *
	 * @param amount 金額
	 * @param incurredOn 発生日
	 * @param receiptAttached 領収書の有無
	 * @param submittedOn 申請日
	 * @throws ClaimRejectedException 申請を受け付けない場合
	 */
	public void validate(Money amount, LocalDate incurredOn, boolean receiptAttached, LocalDate submittedOn) {
	}
}
