package jp.co.fullness.expense.application.exception;

import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 経費申請が存在しない（REQ-5-E1）。
 */
public class ExpenseClaimNotFoundException extends RuntimeException {

	public ExpenseClaimNotFoundException(ExpenseClaimId id) {
		super("経費申請が存在しない: " + id.value());
	}
}
