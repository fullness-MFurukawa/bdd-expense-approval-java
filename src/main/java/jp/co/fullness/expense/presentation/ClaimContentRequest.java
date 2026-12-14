package jp.co.fullness.expense.presentation;

import java.time.LocalDate;

import jp.co.fullness.expense.application.ClaimContent;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 申請と再申請の要求の本文（経費申請の内容）。
 *
 * <p>入力の形式の検証（REQ-1-E5）は、タスク 6.6 でシナリオと一緒に実装する（D-022）。
 *
 * @param type 種別
 * @param amount 金額
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 */
public record ClaimContentRequest(ExpenseType type, Long amount, LocalDate incurredOn, String description,
		Boolean receiptAttached) {

	ClaimContent toContent() {
		return new ClaimContent(type, new Money(amount), incurredOn, description, receiptAttached);
	}
}
