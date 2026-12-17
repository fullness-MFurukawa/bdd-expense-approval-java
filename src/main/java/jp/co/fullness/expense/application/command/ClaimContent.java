package jp.co.fullness.expense.application.command;

import java.time.LocalDate;

/**
 * 経費申請の内容。申請と再申請の Command の一部とする（D-095）。
 *
 * <p>項目は標準の型とし、ドメイン層の型を使用しない。ドメイン層の値への変換は、
 * application.adapter の ClaimContentAdapter が行う。
 *
 * @param type 種別（列挙の値の名前）
 * @param amount 金額（円）
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 */
public record ClaimContent(String type, long amount, LocalDate incurredOn, String description,
		boolean receiptAttached) {
}
