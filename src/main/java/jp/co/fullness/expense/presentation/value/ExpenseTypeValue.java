package jp.co.fullness.expense.presentation.value;

/**
 * 要求と応答の本文で使用する種別（D-096）。
 *
 * <p>値の名前と順序は、ドメイン層の ExpenseType と一致させる。一致は ValueEnumConsistencyTest で検証する。
 * プレゼンテーション層は、ドメイン層の列挙を参照せず、この列挙を使用する。
 */
public enum ExpenseTypeValue {
	/** 交通費 */
	TRANSPORTATION,
	/** 会議費 */
	MEETING,
	/** 備品 */
	EQUIPMENT,
	/** 交際費 */
	ENTERTAINMENT
}
