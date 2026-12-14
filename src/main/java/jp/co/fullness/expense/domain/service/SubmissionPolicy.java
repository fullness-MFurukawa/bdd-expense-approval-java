package jp.co.fullness.expense.domain.service;

import java.time.LocalDate;

import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;

/**
 * 申請の検証。申請と再申請の内容を、定められた順序で検証する。
 *
 * <p>検証の順序は、(1) 金額の下限、(2) 発生日が未来の日付、(3) 申請期限、(4) 領収書 とし、
 * 最初に該当したものだけを通知する（要件定義「6. 制約と前提」）。
 */
@DomainService
public class SubmissionPolicy {

	/** 金額の下限（REQ-1-E1） */
	private static final Money MINIMUM_AMOUNT = new Money(1);
	/** 申請期限の日数。発生日の翌日を1日目と数え、この日数の日まで受け付ける（REQ-1-E3） */
	private static final long DEADLINE_DAYS = 30;
	/** 領収書がなくても受け付ける基準額（REQ-1-E2） */
	private static final Money RECEIPT_EXEMPT_LIMIT = new Money(5_000);

	/**
	 * 申請の内容を検証する（REQ-1-E1 から REQ-1-E4）。
	 *
	 * @param amount 金額
	 * @param incurredOn 発生日
	 * @param receiptAttached 領収書の有無
	 * @param submittedOn 申請日
	 * @throws ClaimRejectedException 申請を受け付けない場合
	 */
	public void validate(Money amount, LocalDate incurredOn, boolean receiptAttached, LocalDate submittedOn) {
		if (MINIMUM_AMOUNT.isGreaterThan(amount)) {
			throw new ClaimRejectedException(RejectionReason.AMOUNT_BELOW_MINIMUM);
		}
		if (incurredOn.isAfter(submittedOn)) {
			throw new ClaimRejectedException(RejectionReason.INCURRED_DATE_IN_FUTURE);
		}
		if (submittedOn.isAfter(incurredOn.plusDays(DEADLINE_DAYS))) {
			throw new ClaimRejectedException(RejectionReason.DEADLINE_PASSED);
		}
		if (amount.isGreaterThan(RECEIPT_EXEMPT_LIMIT) && !receiptAttached) {
			throw new ClaimRejectedException(RejectionReason.RECEIPT_REQUIRED);
		}
	}
}
