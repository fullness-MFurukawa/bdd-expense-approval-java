package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.application.command.SubmitExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;

/**
 * 経費を申請するユースケース（REQ-1）。実装は、
 * application.interactor の SubmitExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface SubmitExpenseClaimUseCase {

	/**
	 * 申請する（REQ-1）。
	 *
	 * @param command 入力
	 * @return 処理の後の経費申請
	 * @throws jp.co.fullness.expense.domain.exception.ClaimRejectedException 申請を受け付けない場合
	 */
	ExpenseClaimResult execute(SubmitExpenseClaimCommand command);
}
