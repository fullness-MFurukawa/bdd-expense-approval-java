package jp.co.fullness.expense.steps.unit;

import jp.co.fullness.expense.domain.exception.ClaimRejectedException;

/**
 * 単体テストのステップ定義のクラスの間で共有する、シナリオごとの状態。
 *
 * <p>PicoContainer が、シナリオごとに新しく作り、ステップ定義のクラスのコンストラクタに注入する。
 */
public class ScenarioContext {

	/** 申請を受け付けなかった場合の例外 */
	private ClaimRejectedException claimRejected;

	public ClaimRejectedException claimRejected() {
		return claimRejected;
	}

	public void setClaimRejected(ClaimRejectedException claimRejected) {
		this.claimRejected = claimRejected;
	}
}
