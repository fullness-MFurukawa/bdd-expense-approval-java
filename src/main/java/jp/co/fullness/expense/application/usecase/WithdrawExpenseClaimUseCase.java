package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.application.command.WithdrawExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;

/**
 * 経費申請を取り下げるユースケース（REQ-6）。実装は、
 * application.interactor の WithdrawExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface WithdrawExpenseClaimUseCase {

	/**
	 * 取り下げる（REQ-6）。
	 *
	 * @param command 入力
	 * @return 処理の後の経費申請
	 * @throws jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaimResult execute(WithdrawExpenseClaimCommand command);
}
