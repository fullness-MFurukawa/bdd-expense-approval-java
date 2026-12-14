package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 経費申請を修正して再申請するユースケース（REQ-4）。実装は、
 * application.interactor の ResubmitExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface ResubmitExpenseClaimUseCase {

	/**
	 * 修正して再申請する（REQ-4）。
	 *
	 * @param id 経費申請の識別子
	 * @param operatorId 操作する社員の識別子
	 * @param content 経費申請の内容
	 * @return 処理の後の経費申請
	 * @throws jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 * @throws jp.co.fullness.expense.domain.exception.ClaimRejectedException 再申請を受け付けない場合
	 */
	ExpenseClaim execute(ExpenseClaimId id, EmployeeId operatorId, ClaimContent content);
}
