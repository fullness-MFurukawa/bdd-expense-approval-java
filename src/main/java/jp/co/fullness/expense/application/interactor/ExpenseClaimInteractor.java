package jp.co.fullness.expense.application.interactor;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jp.co.fullness.expense.application.usecase.ClaimContent;
import jp.co.fullness.expense.application.usecase.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.usecase.ExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.domain.service.ApprovalRoutePolicy;
import jp.co.fullness.expense.domain.service.ApproverRoleResolver;
import jp.co.fullness.expense.domain.service.SubmissionPolicy;

/**
 * 経費申請のユースケースの実装（インタラクター）。ドメイン層の呼び出しの順序を制御し、トランザクションを管理する
 * （application.md、D-069）。
 */
@Service
@Transactional
public class ExpenseClaimInteractor implements ExpenseClaimUseCase {

	private final ExpenseClaimRepository expenseClaimRepository;
	private final EmployeeRepository employeeRepository;
	private final SubmissionPolicy submissionPolicy;
	private final ApprovalRoutePolicy approvalRoutePolicy;
	private final ApproverRoleResolver approverRoleResolver;
	private final Clock clock;

	public ExpenseClaimInteractor(ExpenseClaimRepository expenseClaimRepository, EmployeeRepository employeeRepository,
			SubmissionPolicy submissionPolicy, ApprovalRoutePolicy approvalRoutePolicy,
			ApproverRoleResolver approverRoleResolver, Clock clock) {
		this.expenseClaimRepository = expenseClaimRepository;
		this.employeeRepository = employeeRepository;
		this.submissionPolicy = submissionPolicy;
		this.approvalRoutePolicy = approvalRoutePolicy;
		this.approverRoleResolver = approverRoleResolver;
		this.clock = clock;
	}

	@Override
	public ExpenseClaim submit(EmployeeId operatorId, ClaimContent content) {
		findEmployee(operatorId);
		ExpenseClaim claim = ExpenseClaim.submit(operatorId, content.type(), content.amount(), content.incurredOn(),
				content.description(), content.receiptAttached(), today(), submissionPolicy, approvalRoutePolicy);
		expenseClaimRepository.save(claim);
		return claim;
	}

	@Override
	public ExpenseClaim approve(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = findClaim(id);
		claim.approve(resolveRole(claim, operatorId));
		expenseClaimRepository.save(claim);
		return claim;
	}

	@Override
	public ExpenseClaim sendBack(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = findClaim(id);
		claim.sendBack(resolveRole(claim, operatorId));
		expenseClaimRepository.save(claim);
		return claim;
	}

	@Override
	public ExpenseClaim resubmit(ExpenseClaimId id, EmployeeId operatorId, ClaimContent content) {
		ExpenseClaim claim = findClaim(id);
		findEmployee(operatorId);
		claim.resubmit(operatorId, content.type(), content.amount(), content.incurredOn(), content.description(),
				content.receiptAttached(), today(), submissionPolicy, approvalRoutePolicy);
		expenseClaimRepository.save(claim);
		return claim;
	}

	@Override
	@Transactional(readOnly = true)
	public ExpenseClaim find(ExpenseClaimId id) {
		return findClaim(id);
	}

	@Override
	public ExpenseClaim withdraw(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = findClaim(id);
		findEmployee(operatorId);
		claim.withdraw(operatorId);
		expenseClaimRepository.save(claim);
		return claim;
	}

	@Override
	public ExpenseClaim settle(ExpenseClaimId id, EmployeeId operatorId) {
		ExpenseClaim claim = findClaim(id);
		claim.settle(resolveRole(claim, operatorId));
		expenseClaimRepository.save(claim);
		return claim;
	}

	private ExpenseClaim findClaim(ExpenseClaimId id) {
		return expenseClaimRepository.findById(id).orElseThrow(() -> new ExpenseClaimNotFoundException(id));
	}

	/**
	 * 操作する社員を取得する。登録されていない場合は、操作を受け付けない（D-050）。
	 */
	private Employee findEmployee(EmployeeId id) {
		return employeeRepository.findById(id).orElseThrow(OperationNotAllowedException::new);
	}

	/**
	 * 操作する社員の役割を判定する。役割なしの場合は、操作を受け付けない（D-044）。
	 */
	private ApproverRole resolveRole(ExpenseClaim claim, EmployeeId operatorId) {
		Employee operator = findEmployee(operatorId);
		Employee applicant = employeeRepository.findById(claim.applicantId())
				.orElseThrow(() -> new IllegalStateException("申請者が登録されていない: " + claim.applicantId().value()));
		return approverRoleResolver.resolve(operator, applicant).orElseThrow(OperationNotAllowedException::new);
	}

	private LocalDate today() {
		return LocalDate.now(clock);
	}
}
