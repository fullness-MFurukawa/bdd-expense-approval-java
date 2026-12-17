package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.application.command.WithdrawExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.WithdrawExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * 経費申請を取り下げるユースケースの実装（REQ-6、application.md、D-070）。
 */
@Service
@Transactional
public class WithdrawExpenseClaimInteractor implements WithdrawExpenseClaimUseCase {

	private final ExpenseClaimFinder expenseClaimFinder;
	private final OperatorFinder operatorFinder;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final ExpenseClaimResultAdapter resultAdapter;

	WithdrawExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorFinder operatorFinder,
			ExpenseClaimRepository expenseClaimRepository, ExpenseClaimResultAdapter resultAdapter) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorFinder = operatorFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.resultAdapter = resultAdapter;
	}

	@Override
	public ExpenseClaimResult execute(WithdrawExpenseClaimCommand command) {
		EmployeeId operatorId = new EmployeeId(command.operatorId());
		ExpenseClaim claim = expenseClaimFinder.find(new ExpenseClaimId(command.claimId()));
		operatorFinder.find(operatorId);
		claim.withdraw(operatorId);
		expenseClaimRepository.save(claim);
		return resultAdapter.convert(claim);
	}
}
