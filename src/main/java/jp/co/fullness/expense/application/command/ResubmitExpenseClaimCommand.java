package jp.co.fullness.expense.application.command;

import java.util.UUID;

/**
 * 経費申請を修正して再申請するユースケースの入力（REQ-4、D-095）。項目は標準の型とし、ドメイン層の型を使用しない。
 *
 * @param claimId 経費申請の識別子
 * @param operatorId 操作する社員の識別子
 * @param content 経費申請の内容
 */
public record ResubmitExpenseClaimCommand(UUID claimId, String operatorId, ClaimContent content) {
}
