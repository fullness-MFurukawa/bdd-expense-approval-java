package jp.co.fullness.expense.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;

/**
 * RejectionReason の単体テストのステップ定義（features/domain/model/RejectionReason.feature）。
 *
 * <p>業務の規則は記述しない。RejectionReason の呼び出しと、結果の検証だけを行う。
 */
public class RejectionReasonTestSteps {

	/** 文面 */
	private String message;

	@もし("受け付けない理由 {受け付けない理由} の文面を求める")
	public void findsMessage(RejectionReason reason) {
		message = reason.message();
	}

	@ならば("文面は {文面} になる")
	public void messageIs(String expected) {
		assertThat(message).isEqualTo(expected);
	}
}
