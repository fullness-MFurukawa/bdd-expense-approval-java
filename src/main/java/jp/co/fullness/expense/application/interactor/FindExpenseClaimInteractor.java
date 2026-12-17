package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.application.command.FindExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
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
	private final ExpenseClaimResultAdapter resultAdapter;

	FindExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, ExpenseClaimResultAdapter resultAdapter) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.resultAdapter = resultAdapter;
	}

	@Override
	public ExpenseClaimResult execute(FindExpenseClaimCommand command) {
		return resultAdapter.convert(expenseClaimFinder.find(new ExpenseClaimId(command.claimId())));
	}
}
