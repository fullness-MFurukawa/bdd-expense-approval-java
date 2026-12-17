package jp.co.fullness.expense.application.adapter;

import java.time.LocalDate;

import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 経費申請の内容を、ドメイン層の型で保持する。ClaimContentAdapter の変換先とする（D-095）。
 *
 * @param type 種別
 * @param amount 金額
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 */
public record ClaimContentValues(ExpenseType type, Money amount, LocalDate incurredOn, String description,
		boolean receiptAttached) {
}
