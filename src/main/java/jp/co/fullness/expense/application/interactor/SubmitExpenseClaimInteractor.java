package jp.co.fullness.expense.application.interactor;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.usecase.ClaimContent;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.domain.service.ApprovalRoutePolicy;
import jp.co.fullness.expense.domain.service.SubmissionPolicy;

/**
 * 経費を申請するユースケースの実装（REQ-1、application.md、D-070）。
 */
@Service
@Transactional
public class SubmitExpenseClaimInteractor implements SubmitExpenseClaimUseCase {

	private final OperatorFinder operatorFinder;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final SubmissionPolicy submissionPolicy;
	private final ApprovalRoutePolicy approvalRoutePolicy;
	private final Clock clock;

	SubmitExpenseClaimInteractor(OperatorFinder operatorFinder, ExpenseClaimRepository expenseClaimRepository,
			SubmissionPolicy submissionPolicy, ApprovalRoutePolicy approvalRoutePolicy, Clock clock) {
		this.operatorFinder = operatorFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.submissionPolicy = submissionPolicy;
		this.approvalRoutePolicy = approvalRoutePolicy;
		this.clock = clock;
	}

	@Override
	public ExpenseClaim execute(EmployeeId operatorId, ClaimContent content) {
		operatorFinder.find(operatorId);
		ExpenseClaim claim = ExpenseClaim.submit(operatorId, content.type(), content.amount(), content.incurredOn(),
				content.description(), content.receiptAttached(), LocalDate.now(clock), submissionPolicy,
				approvalRoutePolicy);
		expenseClaimRepository.save(claim);
		return claim;
	}
}
