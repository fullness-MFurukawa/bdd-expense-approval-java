package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.usecase.FindExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 経費申請を参照するユースケースの実装（REQ-5、application.md、D-063、D-070）。
 */
@Service
@Transactional(readOnly = true)
public class FindExpenseClaimInteractor implements FindExpenseClaimUseCase {

	private final ExpenseClaimFinder expenseClaimFinder;

	FindExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder) {
		this.expenseClaimFinder = expenseClaimFinder;
	}

	@Override
	public ExpenseClaim execute(ExpenseClaimId id) {
		return expenseClaimFinder.find(id);
	}
}
