package jp.co.fullness.expense.presentation.value;

/**
 * 要求と応答の本文で使用する承認者の役割（D-096）。
 *
 * <p>値の名前と順序は、ドメイン層の ApproverRole と一致させる。一致は ValueEnumConsistencyTest で検証する。
 * プレゼンテーション層は、ドメイン層の列挙を参照せず、この列挙を使用する。
 */
public enum ApproverRoleValue {
	/** 上長 */
	SUPERVISOR,
	/** 部門長 */
	DEPARTMENT_HEAD,
	/** 経理 */
	ACCOUNTING
}
