package jp.co.fullness.expense.application.command;

import java.util.UUID;

/**
 * 経費申請を参照するユースケースの入力（REQ-5、D-095）。項目は標準の型とし、ドメイン層の型を使用しない。
 *
 * @param claimId 経費申請の識別子
 */
public record FindExpenseClaimCommand(UUID claimId) {
}
