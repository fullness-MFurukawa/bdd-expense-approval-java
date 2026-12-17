package jp.co.fullness.expense.domain.model;

import java.time.LocalDate;
import java.util.List;

/**
 * 経費申請の組み立ての元になる値（D-094）。
 *
 * <p>値を保持するだけとし、検証は行わない。経費申請は、{@link ExpenseClaimFactoryImpl} がこの値から組み立てる。
 *
 * @param id 経費申請の識別子
 * @param applicantId 申請者
 * @param type 種別
 * @param amount 金額
 * @param incurredOn 発生日
 * @param description 摘要
 * @param receiptAttached 領収書の有無
 * @param status 状態
 * @param approvalRoute 承認ルート
 * @param approvedRoles 承認の記録（承認した役割を、承認の順序で保持する）
 */
public record ExpenseClaimSnapshot(ExpenseClaimId id, EmployeeId applicantId, ExpenseType type, Money amount,
		LocalDate incurredOn, String description, boolean receiptAttached, ClaimStatus status,
		ApprovalRoute approvalRoute, List<ApproverRole> approvedRoles) {
}
