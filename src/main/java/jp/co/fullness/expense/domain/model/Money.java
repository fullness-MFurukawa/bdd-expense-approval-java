package jp.co.fullness.expense.domain.model;

/**
 * 金額。円単位の整数を保持する。
 *
 * <p>下限の検証は行わない（申請の検証で扱う。D-008）。
 *
 * @param value 金額（円）
 */
public record Money(long value) {
}
