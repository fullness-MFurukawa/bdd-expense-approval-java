package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

	SettleExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorRoleFinder operatorRoleFinder,
			ExpenseClaimRepository expenseClaimRepository) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorRoleFinder = operatorRoleFinder;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@Override
	public ExpenseClaim execute(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = expenseClaimFinder.find(id);
		claim.settle(operatorRoleFinder.find(claim, operatorId));
		expenseClaimRepository.save(claim);
		return claim;
	}
}
