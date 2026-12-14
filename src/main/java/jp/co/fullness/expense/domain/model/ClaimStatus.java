package jp.co.fullness.expense.domain.model;

/**
 * 経費申請の状態。
 */
public enum ClaimStatus {
	/** 承認待ち */
	PENDING_APPROVAL,
	/** 差戻し */
	RETURNED,
	/** 承認済み */
	APPROVED,
	/** 精算済み */
	SETTLED,
	/** 取下げ済み */
	WITHDRAWN
}
