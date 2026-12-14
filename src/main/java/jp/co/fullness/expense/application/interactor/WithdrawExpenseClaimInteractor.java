package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

	WithdrawExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorFinder operatorFinder,
			ExpenseClaimRepository expenseClaimRepository) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorFinder = operatorFinder;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@Override
	public ExpenseClaim execute(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = expenseClaimFinder.find(id);
		operatorFinder.find(operatorId);
		claim.withdraw(operatorId);
		expenseClaimRepository.save(claim);
		return claim;
	}
}
