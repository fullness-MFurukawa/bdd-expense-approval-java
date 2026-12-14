package jp.co.fullness.expense.domain.model;

import java.util.List;
import java.util.Optional;

/**
 * 承認ルート。承認者の役割を、承認の順序で保持する。
 *
 * @param roles 承認者の役割（承認の順序）
 */
public record ApprovalRoute(List<ApproverRole> roles) {

	/**
	 * 次の承認者を求める（REQ-2）。
	 *
	 * @param approvedRoles 承認の記録（承認した役割を、承認の順序で保持する）
	 * @return 次の承認者の役割。承認ルートのすべての役割が承認した場合は空
	 */
	public Optional<ApproverRole> nextApprover(List<ApproverRole> approvedRoles) {
		if (approvedRoles.size() >= roles.size()) {
			return Optional.empty();
		}
		return Optional.of(roles.get(approvedRoles.size()));
	}
}
