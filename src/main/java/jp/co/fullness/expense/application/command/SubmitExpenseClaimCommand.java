package jp.co.fullness.expense.application.command;

/**
 * 経費を申請するユースケースの入力（REQ-1、D-095）。項目は標準の型とし、ドメイン層の型を使用しない。
 *
 * @param operatorId 操作する社員（申請者）の識別子
 * @param content 経費申請の内容
 */
public record SubmitExpenseClaimCommand(String operatorId, ClaimContent content) {
}
