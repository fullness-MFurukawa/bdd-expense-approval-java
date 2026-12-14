package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 経費申請を参照するユースケース（REQ-5）。実装は、
 * application.interactor の FindExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface FindExpenseClaimUseCase {

	/**
	 * 参照する（REQ-5）。
	 *
	 * @param id 経費申請の識別子
	 * @return 経費申請
	 * @throws jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException 経費申請が存在しない場合
	 */
	ExpenseClaim execute(ExpenseClaimId id);
}
