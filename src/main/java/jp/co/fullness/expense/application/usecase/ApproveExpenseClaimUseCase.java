package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.application.command.ApproveExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;

/**
 * 経費申請を承認するユースケース（REQ-2）。実装は、
 * application.interactor の ApproveExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface ApproveExpenseClaimUseCase {

	/**
	 * 承認する（REQ-2）。
	 *
	 * @param command 入力
	 * @return 処理の後の経費申請
	 * @throws jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaimResult execute(ApproveExpenseClaimCommand command);
}
