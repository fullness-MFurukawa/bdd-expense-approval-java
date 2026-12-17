package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.application.command.SettleExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;

/**
 * 経費申請を精算するユースケース（REQ-7）。実装は、
 * application.interactor の SettleExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface SettleExpenseClaimUseCase {

	/**
	 * 精算する（REQ-7）。
	 *
	 * @param command 入力
	 * @return 処理の後の経費申請
	 * @throws jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaimResult execute(SettleExpenseClaimCommand command);
}
