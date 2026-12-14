package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * 経費申請を取得する、インタラクターの共通の部品（application.md「経費申請の取得」、D-070）。
 */
@Component
class ExpenseClaimFinder {

	private final ExpenseClaimRepository expenseClaimRepository;

	ExpenseClaimFinder(ExpenseClaimRepository expenseClaimRepository) {
		this.expenseClaimRepository = expenseClaimRepository;
	}

	/**
	 * 経費申請を取得する。
	 *
	 * @throws ExpenseClaimNotFoundException 経費申請が存在しない場合
	 */
	ExpenseClaim find(ExpenseClaimId id) {
		return expenseClaimRepository.findById(id).orElseThrow(() -> new ExpenseClaimNotFoundException(id));
	}
}
