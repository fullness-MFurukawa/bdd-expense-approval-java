package jp.co.fullness.expense.domain.service;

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
public class ApprovalRoutePolicy {

	/**
	 * 承認ルートを決定する（REQ-1-B）。
	 *
	 * <p>REQ-1-A1 から REQ-1-A3 の規則は、段階5でシナリオと一緒に実装する。
	 *
	 * @param type 種別
	 * @param amount 金額
	 * @return 承認ルート
	 */
	public ApprovalRoute decide(ExpenseType type, Money amount) {
		return new ApprovalRoute(List.of(ApproverRole.SUPERVISOR));
	}
}
