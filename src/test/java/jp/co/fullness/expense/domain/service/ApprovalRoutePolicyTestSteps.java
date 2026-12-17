package jp.co.fullness.expense.domain.service;

import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.steps.unit.ScenarioContext;

/**
 * ApprovalRoutePolicy の単体テストのステップ定義（features/domain/service/ApprovalRoutePolicy.feature）。
 *
 * <p>業務の規則は記述しない。ApprovalRoutePolicy の呼び出しだけを行う。
 * 決定した承認ルートは ScenarioContext に設定し、共通ステップ（steps.unit）で検証する。
 */
public class ApprovalRoutePolicyTestSteps {

	private final ScenarioContext context;

	/** 承認ルートの決定 */
	private final ApprovalRoutePolicy approvalRoutePolicy = new ApprovalRoutePolicy();

	public ApprovalRoutePolicyTestSteps(ScenarioContext context) {
		this.context = context;
	}

	@もし("{金額} の {種別} の承認ルートを決定する")
	public void decidesApprovalRoute(Money amount, ExpenseType type) {
		context.setApprovalRoute(approvalRoutePolicy.decide(type, amount));
	}
}
