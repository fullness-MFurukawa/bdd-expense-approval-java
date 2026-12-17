package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Component;

import io.cucumber.spring.ScenarioScope;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * インタラクターの結合テストで、ステップ定義のクラスの間で共有する、シナリオごとの状態。
 */
@Component
@ScenarioScope
public class InteractorScenarioContext {

	/** 登録された経費申請の識別子 */
	private ExpenseClaimId claimId;
	/** 操作を受け付けなかった例外 */
	private OperationNotAllowedException operationNotAllowed;

	public ExpenseClaimId claimId() {
		return claimId;
	}

	public void setClaimId(ExpenseClaimId claimId) {
		this.claimId = claimId;
	}

	public OperationNotAllowedException operationNotAllowed() {
		return operationNotAllowed;
	}

	public void setOperationNotAllowed(OperationNotAllowedException operationNotAllowed) {
		this.operationNotAllowed = operationNotAllowed;
	}
}
