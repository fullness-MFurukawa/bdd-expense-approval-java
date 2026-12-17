package jp.co.fullness.expense.application.command;

import java.util.UUID;

/**
 * 経費申請を取り下げるユースケースの入力（REQ-6、D-095）。項目は標準の型とし、ドメイン層の型を使用しない。
 *
 * @param claimId 経費申請の識別子
 * @param operatorId 操作する社員の識別子
 */
public record WithdrawExpenseClaimCommand(UUID claimId, String operatorId) {
}
