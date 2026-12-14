package jp.co.fullness.expense.domain.service;

import java.util.Optional;

import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.Employee;

/**
 * 役割の判定。操作する社員の役割を、申請者との関係から定める。
 *
 * <p>判定の順序は、要件定義「6. 制約と前提」に従う。対応するシナリオは申請 API に対して実行するため、
 * 実装はタスク 6.5 と 6.6 で行う（D-022）。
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
		throw new UnsupportedOperationException("未実装：役割の判定");
	}
}
