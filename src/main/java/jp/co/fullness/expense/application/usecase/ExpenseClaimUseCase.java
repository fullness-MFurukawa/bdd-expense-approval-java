package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 経費申請のユースケース（要件定義 REQ-1 から REQ-7）。実装は、application.interactor の
 * ExpenseClaimInteractor が行う（application.md、D-069）。
 *
 * <p>いずれの処理も、処理の後の経費申請を返す。
 */
public interface ExpenseClaimUseCase {

	/**
	 * 申請する（REQ-1）。
	 *
	 * @param operatorId 操作する社員（申請者）の識別子
	 * @param content 経費申請の内容
	 * @throws jp.co.fullness.expense.domain.exception.ClaimRejectedException 申請を受け付けない場合
	 */
	ExpenseClaim submit(EmployeeId operatorId, ClaimContent content);

	/**
	 * 承認する（REQ-2）。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaim approve(ExpenseClaimId id, EmployeeId operatorId);

	/**
	 * 差し戻す（REQ-3）。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaim sendBack(ExpenseClaimId id, EmployeeId operatorId);

	/**
	 * 修正して再申請する（REQ-4）。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 * @throws jp.co.fullness.expense.domain.exception.ClaimRejectedException 再申請を受け付けない場合
	 */
	ExpenseClaim resubmit(ExpenseClaimId id, EmployeeId operatorId, ClaimContent content);

	/**
	 * 参照する（REQ-5）。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 */
	ExpenseClaim find(ExpenseClaimId id);

	/**
	 * 取り下げる（REQ-6）。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaim withdraw(ExpenseClaimId id, EmployeeId operatorId);

	/**
	 * 精算する（REQ-7）。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 * @throws jp.co.fullness.expense.domain.exception.OperationNotAllowedException 操作を受け付けない場合
	 */
	ExpenseClaim settle(ExpenseClaimId id, EmployeeId operatorId);
}
