package jp.co.fullness.expense.steps.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.RejectionReason;

/**
 * 単体テストの共通ステップ。複数の .feature で使用するステップを定義する。
 *
 * <p>業務の規則は記述しない。結果の検証だけを行う。
 */
public class CommonSteps {

	private final ScenarioContext context;

	public CommonSteps(ScenarioContext context) {
		this.context = context;
	}

	@ならば("申請は受け付けられる")
	public void submissionIsAccepted() {
		assertThat(context.claimRejected()).isNull();
	}

	@ならば("申請は{受け付けない理由}ため受け付けられない")
	public void submissionIsRejectedBecause(RejectionReason reason) {
		assertThat(context.claimRejected()).isNotNull();
		assertThat(context.claimRejected().reason()).isEqualTo(reason);
	}

	@ならば("承認ルートは {承認ルート} になる")
	public void approvalRouteIs(ApprovalRoute approvalRoute) {
		assertThat(context.approvalRoute()).isEqualTo(approvalRoute);
	}
}
