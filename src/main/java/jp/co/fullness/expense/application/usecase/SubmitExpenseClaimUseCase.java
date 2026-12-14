package jp.co.fullness.expense.application.usecase;

import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;

/**
 * 経費を申請するユースケース（REQ-1）。実装は、
 * application.interactor の SubmitExpenseClaimInteractor が行う（application.md、D-070）。
 */
public interface SubmitExpenseClaimUseCase {

	/**
	 * 申請する（REQ-1）。
	 *
	 * @param operatorId 操作する社員（申請者）の識別子
	 * @param content 経費申請の内容
	 * @return 処理の後の経費申請
	 * @throws jp.co.fullness.expense.domain.exception.ClaimRejectedException 申請を受け付けない場合
	 */
	ExpenseClaim execute(EmployeeId operatorId, ClaimContent content);
}
