package jp.co.fullness.expense.domain.service;

import java.util.Optional;

import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.Employee;

/**
 * 役割の判定。操作する社員の役割を、申請者との関係から定める。
 *
 * <p>判定の順序は、要件定義「6. 制約と前提」に従う。上長、部門長、経理の順に判定し、いずれにも該当しなければ
 * 役割なしとする。操作する社員が申請者本人であれば役割なしとする規則は、対応するシナリオとともに
 * タスク 6.6 で実装する（D-022）。
 */
@DomainService
public class ApproverRoleResolver {

	/**
	 * 役割を判定する。
	 *
	 * @param operator 操作する社員
	 * @param applicant 申請者
	 * @return 操作する社員の役割。役割なしの場合は空
	 */
	public Optional<ApproverRole> resolve(Employee operator, Employee applicant) {
		if (operator.id().equals(applicant.supervisorId())) {
			return Optional.of(ApproverRole.SUPERVISOR);
		}
		if (operator.id().equals(applicant.departmentHeadId())) {
			return Optional.of(ApproverRole.DEPARTMENT_HEAD);
		}
		if (operator.accountingStaff()) {
			return Optional.of(ApproverRole.ACCOUNTING);
		}
		return Optional.empty();
	}
}
