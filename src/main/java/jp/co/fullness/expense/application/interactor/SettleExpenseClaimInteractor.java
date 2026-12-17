package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.application.command.SettleExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.SettleExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * 経費申請を精算するユースケースの実装（REQ-7、application.md、D-070）。
 */
@Service
@Transactional
public class SettleExpenseClaimInteractor implements SettleExpenseClaimUseCase {

	private final ExpenseClaimFinder expenseClaimFinder;
	private final OperatorRoleFinder operatorRoleFinder;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final ExpenseClaimResultAdapter resultAdapter;

	SettleExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorRoleFinder operatorRoleFinder,
			ExpenseClaimRepository expenseClaimRepository, ExpenseClaimResultAdapter resultAdapter) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorRoleFinder = operatorRoleFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.resultAdapter = resultAdapter;
	}

	@Override
	public ExpenseClaimResult execute(SettleExpenseClaimCommand command) {
		ExpenseClaim claim = expenseClaimFinder.find(new ExpenseClaimId(command.claimId()));
		claim.settle(operatorRoleFinder.find(claim, new EmployeeId(command.operatorId())));
		expenseClaimRepository.save(claim);
		return resultAdapter.convert(claim);
	}
}
