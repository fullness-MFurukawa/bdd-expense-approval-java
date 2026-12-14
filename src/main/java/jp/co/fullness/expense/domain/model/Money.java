package jp.co.fullness.expense.domain.model;

/**
 * 金額。円単位の整数を保持する。
 *
 * <p>下限の検証は行わない（申請の検証で扱う。D-008）。
 *
 * @param value 金額（円）
 */
public record Money(long value) {

	/**
	 * 金額が上回る。
	 *
	 * @param other 比べる金額
	 * @return この金額が、比べる金額を上回る場合は true
	 */
	public boolean isGreaterThan(Money other) {
		throw new UnsupportedOperationException("未実装：金額が上回る");
	}
}
