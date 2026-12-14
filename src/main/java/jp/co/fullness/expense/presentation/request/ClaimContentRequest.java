package jp.co.fullness.expense.presentation.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jp.co.fullness.expense.application.usecase.ClaimContent;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 申請と再申請の要求の本文（経費申請の内容）。
 *
 * <p>入力の形式を検証する（REQ-1-E5、D-066）。5つの項目は必須とし、摘要は空を許さない。
 * 規程にない種別は、本文を読み取る際に変換できず、入力の形式の誤りとなる。
 *
 * @param type 種別
 * @param amount 金額
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 */
public record ClaimContentRequest(@NotNull ExpenseType type, @NotNull Long amount, @NotNull LocalDate incurredOn,
		@NotEmpty String description, @NotNull Boolean receiptAttached) {

	public ClaimContent toContent() {
		return new ClaimContent(type, new Money(amount), incurredOn, description, receiptAttached);
	}
}
