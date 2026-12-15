package jp.co.fullness.expense.presentation.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "経費申請の内容")
public record ClaimContentRequest(
		@Schema(description = "種別") @NotNull ExpenseType type,
		@Schema(description = "金額（円）", example = "3000") @NotNull Long amount,
		@Schema(description = "発生日") @NotNull LocalDate incurredOn,
		@Schema(description = "摘要", example = "顧客訪問の交通費") @NotEmpty String description,
		@Schema(description = "領収書の有無") @NotNull Boolean receiptAttached) {

	public ClaimContent toContent() {
		return new ClaimContent(type, new Money(amount), incurredOn, description, receiptAttached);
	}
}
