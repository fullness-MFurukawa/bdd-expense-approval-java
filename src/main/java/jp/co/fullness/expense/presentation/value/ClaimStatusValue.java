package jp.co.fullness.expense.presentation.value;

/**
 * 要求と応答の本文で使用する経費申請の状態（D-096）。
 *
 * <p>値の名前と順序は、ドメイン層の ClaimStatus と一致させる。一致は ValueEnumConsistencyTest で検証する。
 * プレゼンテーション層は、ドメイン層の列挙を参照せず、この列挙を使用する。
 */
public enum ClaimStatusValue {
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
