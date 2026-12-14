package jp.co.fullness.expense.application.interactor;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.usecase.ClaimContent;
import jp.co.fullness.expense.application.usecase.ResubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.domain.service.ApprovalRoutePolicy;
import jp.co.fullness.expense.domain.service.SubmissionPolicy;

/**
 * 経費申請を修正して再申請するユースケースの実装（REQ-4、application.md、D-070）。
 */
@Service
@Transactional
public class ResubmitExpenseClaimInteractor implements ResubmitExpenseClaimUseCase {

	private final ExpenseClaimFinder expenseClaimFinder;
	private final OperatorFinder operatorFinder;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final SubmissionPolicy submissionPolicy;
	private final ApprovalRoutePolicy approvalRoutePolicy;
	private final Clock clock;

	ResubmitExpenseClaimInteractor(ExpenseClaimFinder expenseClaimFinder, OperatorFinder operatorFinder,
			ExpenseClaimRepository expenseClaimRepository, SubmissionPolicy submissionPolicy,
			ApprovalRoutePolicy approvalRoutePolicy, Clock clock) {
		this.expenseClaimFinder = expenseClaimFinder;
		this.operatorFinder = operatorFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.submissionPolicy = submissionPolicy;
		this.approvalRoutePolicy = approvalRoutePolicy;
		this.clock = clock;
	}

	@Override
	public ExpenseClaim execute(ExpenseClaimId id, EmployeeId operatorId, ClaimContent content) {
		ExpenseClaim claim = expenseClaimFinder.find(id);
		operatorFinder.find(operatorId);
		claim.resubmit(operatorId, content.type(), content.amount(), content.incurredOn(), content.description(),
				content.receiptAttached(), LocalDate.now(clock), submissionPolicy, approvalRoutePolicy);
		expenseClaimRepository.save(claim);
		return claim;
	}
}
