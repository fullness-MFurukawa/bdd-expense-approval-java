package jp.co.fullness.expense.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;

/**
 * ApprovalRoute の単体テストのステップ定義（features/domain/model/ApprovalRoute.feature）。
 *
 * <p>業務の規則は記述しない。ApprovalRoute の呼び出しと、結果の検証だけを行う。
 */
public class ApprovalRouteTestSteps {

	/** 承認ルート */
	private ApprovalRoute approvalRoute;
	/** 次の承認者 */
	private Optional<ApproverRole> nextApprover;

	@前提("承認ルートは {承認ルート} である")
	public void approvalRouteIsGiven(ApprovalRoute approvalRoute) {
		this.approvalRoute = approvalRoute;
	}

	@もし("承認の記録が {承認の記録} のときの、次の承認者を求める")
	public void findsNextApprover(List<ApproverRole> approvedRoles) {
		nextApprover = approvalRoute.nextApprover(approvedRoles);
	}

	@ならば("次の承認者は{役割}になる")
	public void nextApproverIs(ApproverRole role) {
		assertThat(nextApprover).isEqualTo(Optional.of(role));
	}

	@ならば("次の承認者はいない")
	public void noNextApprover() {
		assertThat(nextApprover).isEmpty();
	}
}
