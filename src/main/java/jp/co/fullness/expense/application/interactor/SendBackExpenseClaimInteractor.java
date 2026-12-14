package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

	SendBackExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorRoleFinder operatorRoleFinder,
			ExpenseClaimRepository expenseClaimRepository) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorRoleFinder = operatorRoleFinder;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@Override
	public ExpenseClaim execute(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = expenseClaimFinder.find(id);
		claim.sendBack(operatorRoleFinder.find(claim, operatorId));
		expenseClaimRepository.save(claim);
		return claim;
	}
}
