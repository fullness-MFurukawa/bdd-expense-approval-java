package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.application.command.SendBackExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * 経費申請を差し戻すユースケースの実装（REQ-3、application.md、D-070）。
 */
@Service
@Transactional
public class SendBackExpenseClaimInteractor implements SendBackExpenseClaimUseCase {

	private final ExpenseClaimFinder expenseClaimFinder;
	private final OperatorRoleFinder operatorRoleFinder;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final ExpenseClaimResultAdapter resultAdapter;

	SendBackExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorRoleFinder operatorRoleFinder,
			ExpenseClaimRepository expenseClaimRepository, ExpenseClaimResultAdapter resultAdapter) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorRoleFinder = operatorRoleFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.resultAdapter = resultAdapter;
	}

	@Override
	public ExpenseClaimResult execute(SendBackExpenseClaimCommand command) {
		ExpenseClaim claim = expenseClaimFinder.find(new ExpenseClaimId(command.claimId()));
		claim.sendBack(operatorRoleFinder.find(claim, new EmployeeId(command.operatorId())));
		expenseClaimRepository.save(claim);
		return resultAdapter.convert(claim);
	}
}
