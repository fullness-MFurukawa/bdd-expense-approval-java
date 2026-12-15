package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.domain.exception.InternalException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.domain.service.ApproverRoleResolver;

/**
 * 操作する社員の役割を取得する、インタラクターの共通の部品（application.md「操作する社員の役割」、D-070）。
 * 役割の判定は、ドメインサービスの ApproverRoleResolver が行う。
 */
@Component
class OperatorRoleFinder {

	private final OperatorFinder operatorFinder;
	private final EmployeeRepository employeeRepository;
	private final ApproverRoleResolver approverRoleResolver;

	OperatorRoleFinder(OperatorFinder operatorFinder, EmployeeRepository employeeRepository,
			ApproverRoleResolver approverRoleResolver) {
		this.operatorFinder = operatorFinder;
		this.employeeRepository = employeeRepository;
		this.approverRoleResolver = approverRoleResolver;
	}

	/**
	 * 経費申請に対する、操作する社員の役割を取得する。役割なしの場合は、操作を受け付けない（D-044）。
	 *
	 * @throws OperationNotAllowedException 操作する社員が登録されていない場合、または役割なしの場合
	 * @throws InternalException 経費申請の申請者が登録されていない場合（D-064、D-072）
	 */
	ApproverRole find(ExpenseClaim claim, EmployeeId operatorId) {
		Employee operator = operatorFinder.find(operatorId);
		Employee applicant = employeeRepository.findById(claim.applicantId())
				.orElseThrow(() -> new InternalException("申請者が登録されていない: " + claim.applicantId().value()));
		return approverRoleResolver.resolve(operator, applicant).orElseThrow(OperationNotAllowedException::new);
	}
}
