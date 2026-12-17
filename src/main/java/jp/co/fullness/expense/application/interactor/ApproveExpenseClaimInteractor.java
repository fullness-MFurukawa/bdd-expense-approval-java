package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.application.command.ApproveExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * 経費申請を承認するユースケースの実装（REQ-2、application.md、D-070）。
 */
@Service
@Transactional
public class ApproveExpenseClaimInteractor implements ApproveExpenseClaimUseCase {

	private final ExpenseClaimFinder expenseClaimFinder;
	private final OperatorRoleFinder operatorRoleFinder;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final ExpenseClaimResultAdapter resultAdapter;

	ApproveExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorRoleFinder operatorRoleFinder,
			ExpenseClaimRepository expenseClaimRepository, ExpenseClaimResultAdapter resultAdapter) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorRoleFinder = operatorRoleFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.resultAdapter = resultAdapter;
	}

	@Override
	public ExpenseClaimResult execute(ApproveExpenseClaimCommand command) {
		ExpenseClaim claim = expenseClaimFinder.find(new ExpenseClaimId(command.claimId()));
		claim.approve(operatorRoleFinder.find(claim, new EmployeeId(command.operatorId())));
		expenseClaimRepository.save(claim);
		return resultAdapter.convert(claim);
	}
}
