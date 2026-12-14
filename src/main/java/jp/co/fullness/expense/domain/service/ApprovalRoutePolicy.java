package jp.co.fullness.expense.domain.service;

import java.util.ArrayList;
import java.util.List;

import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 承認ルートの決定。金額と種別から承認ルートを決定する。
 *
 * <p>規則は、対応するシナリオが .feature に存在するものだけを実装する（D-022）。
 */
@DomainService
public class ApprovalRoutePolicy {

	/** 上長のみで承認できる基準額（REQ-1-A1） */
	private static final Money SUPERVISOR_ONLY_LIMIT = new Money(10_000);
	/** 経理の承認を必要とする基準額（REQ-1-A2） */
	private static final Money ACCOUNTING_APPROVAL_LIMIT = new Money(100_000);

	/**
	 * 承認ルートを決定する（REQ-1-B、REQ-1-A1 から REQ-1-A3）。
	 *
	 * <p>承認ルートは、上長、部門長、経理の順とする。部門長は1回だけ含める。
	 *
	 * @param type 種別
	 * @param amount 金額
	 * @return 承認ルート
	 */
	public ApprovalRoute decide(ExpenseType type, Money amount) {
		List<ApproverRole> roles = new ArrayList<>();
		roles.add(ApproverRole.SUPERVISOR);
		if (amount.isGreaterThan(SUPERVISOR_ONLY_LIMIT) || type == ExpenseType.ENTERTAINMENT) {
			roles.add(ApproverRole.DEPARTMENT_HEAD);
		}
		if (amount.isGreaterThan(ACCOUNTING_APPROVAL_LIMIT)) {
			roles.add(ApproverRole.ACCOUNTING);
		}
		return new ApprovalRoute(List.copyOf(roles));
	}
}
