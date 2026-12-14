package jp.co.fullness.expense.presentation.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseType;

/**
 * 応答の本文（経費申請）。種別、状態、役割は、列挙の値の名前で表す（D-051）。
 *
 * @param nextApprover 次の承認者。いない場合は null
 */
public record ExpenseClaimResponse(UUID id, String applicantId, ExpenseType type, long amount, LocalDate incurredOn,
		String description, boolean receiptAttached, ClaimStatus status, List<ApproverRole> approvalRoute,
		ApproverRole nextApprover) {

	public static ExpenseClaimResponse from(ExpenseClaim claim) {
		return new ExpenseClaimResponse(claim.id().value(), claim.applicantId().value(), claim.type(),
				claim.amount().value(), claim.incurredOn(), claim.description(), claim.receiptAttached(),
				claim.status(), claim.approvalRoute().roles(), claim.nextApprover().orElse(null));
	}
}
