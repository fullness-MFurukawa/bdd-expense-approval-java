package jp.co.fullness.expense.application.interactor;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.adapter.ClaimContentAdapter;
import jp.co.fullness.expense.application.adapter.ClaimContentValues;
import jp.co.fullness.expense.application.adapter.ExpenseClaimResultAdapter;
import jp.co.fullness.expense.application.command.SubmitExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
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
	private final ClaimContentAdapter contentAdapter;
	private final ExpenseClaimResultAdapter resultAdapter;

	SubmitExpenseClaimInteractor(OperatorFinder operatorFinder, ExpenseClaimRepository expenseClaimRepository,
			SubmissionPolicy submissionPolicy, ApprovalRoutePolicy approvalRoutePolicy, Clock clock,
			ClaimContentAdapter contentAdapter, ExpenseClaimResultAdapter resultAdapter) {
		this.operatorFinder = operatorFinder;
		this.expenseClaimRepository = expenseClaimRepository;
		this.submissionPolicy = submissionPolicy;
		this.approvalRoutePolicy = approvalRoutePolicy;
		this.clock = clock;
		this.contentAdapter = contentAdapter;
		this.resultAdapter = resultAdapter;
	}

	@Override
	public ExpenseClaimResult execute(SubmitExpenseClaimCommand command) {
		EmployeeId operatorId = new EmployeeId(command.operatorId());
		ClaimContentValues content = contentAdapter.convert(command.content());
		operatorFinder.find(operatorId);
		ExpenseClaim claim = ExpenseClaim.submit(operatorId, content.type(), content.amount(), content.incurredOn(),
				content.description(), content.receiptAttached(), LocalDate.now(clock), submissionPolicy,
				approvalRoutePolicy);
		expenseClaimRepository.save(claim);
		return resultAdapter.convert(claim);
	}
}
