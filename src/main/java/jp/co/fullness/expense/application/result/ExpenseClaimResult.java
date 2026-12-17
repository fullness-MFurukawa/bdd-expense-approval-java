package jp.co.fullness.expense.application.result;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * ユースケースの結果（経費申請の内容）。すべてのユースケースで共有する（D-095）。
 *
 * <p>項目は標準の型とし、ドメイン層の型を使用しない。種別、状態、役割は、列挙の値の名前で表す。
 * 経費申請からの変換は、application.adapter の ExpenseClaimResultAdapter が行う。
 *
 * @param id 経費申請の識別子
 * @param applicantId 申請者（社員の識別子）
 * @param type 種別
 * @param amount 金額（円）
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 * @param status 状態
 * @param approvalRoute 承認ルート（役割を承認の順序に並べたもの）
 * @param nextApprover 次の承認者（役割）。いない場合は null
 */
public record ExpenseClaimResult(UUID id, String applicantId, String type, long amount, LocalDate incurredOn,
		String description, boolean receiptAttached, String status, List<String> approvalRoute,
		String nextApprover) {
}
