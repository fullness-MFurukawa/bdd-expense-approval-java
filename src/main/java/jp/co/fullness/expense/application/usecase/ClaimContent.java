package jp.co.fullness.expense.application.usecase;

import java.time.LocalDate;

import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 経費申請の内容。申請と再申請の入力に使用する。
 *
 * @param type 種別
 * @param amount 金額
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 */
public record ClaimContent(ExpenseType type, Money amount, LocalDate incurredOn, String description,
		boolean receiptAttached) {
}
