package jp.co.fullness.expense.presentation.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import jp.co.fullness.expense.presentation.value.ApproverRoleValue;
import jp.co.fullness.expense.presentation.value.ClaimStatusValue;
import jp.co.fullness.expense.presentation.value.ExpenseTypeValue;

/**
 * 応答の本文（経費申請）。種別、状態、役割は、列挙の値の名前で表す（D-051）。
 *
 * <p>値の保持だけを担当する。ユースケースの結果からの変換は、presentation.adapter の ExpenseClaimResponseAdapter が行う（D-096）。
 *
 * @param nextApprover 次の承認者。いない場合は null
 */
@Schema(description = "経費申請")
public record ExpenseClaimResponse(
		@Schema(description = "経費申請の識別子") UUID id,
		@Schema(description = "申請者（社員の識別子）") String applicantId,
		@Schema(description = "種別") ExpenseTypeValue type,
		@Schema(description = "金額（円）") long amount,
		@Schema(description = "発生日") LocalDate incurredOn,
		@Schema(description = "摘要") String description,
		@Schema(description = "領収書の有無") boolean receiptAttached,
		@Schema(description = "状態") ClaimStatusValue status,
		@Schema(description = "承認ルート（役割を承認の順序に並べたもの）") List<ApproverRoleValue> approvalRoute,
		@Schema(description = "次の承認者（役割）。次の承認者がいない場合は null") ApproverRoleValue nextApprover) {
}
