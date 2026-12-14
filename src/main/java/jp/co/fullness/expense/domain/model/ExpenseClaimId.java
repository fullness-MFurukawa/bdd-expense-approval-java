package jp.co.fullness.expense.domain.model;

import java.util.UUID;

/**
 * 経費申請の識別子。
 *
 * @param value 識別子
 */
public record ExpenseClaimId(UUID value) {

	/**
	 * 新しい経費申請の識別子を生成する。
	 *
	 * @return 新しい経費申請の識別子
	 */
	public static ExpenseClaimId generate() {
		return new ExpenseClaimId(UUID.randomUUID());
	}
}
