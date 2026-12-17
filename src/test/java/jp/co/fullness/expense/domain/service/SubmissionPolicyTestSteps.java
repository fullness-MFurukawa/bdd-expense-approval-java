package jp.co.fullness.expense.domain.service;

import java.time.LocalDate;

import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.steps.unit.ScenarioContext;

/**
 * SubmissionPolicy の単体テストのステップ定義（features/domain/service/SubmissionPolicy.feature）。
 *
 * <p>業務の規則は記述しない。SubmissionPolicy の呼び出しだけを行う。
 * 受け付けなかった場合の例外は ScenarioContext に設定し、共通ステップ（steps.unit）で検証する。
 */
public class SubmissionPolicyTestSteps {

	private final ScenarioContext context;

	/** 申請の検証 */
	private final SubmissionPolicy submissionPolicy = new SubmissionPolicy();

	/** 申請日 */
	private LocalDate submittedOn;

	public SubmissionPolicyTestSteps(ScenarioContext context) {
		this.context = context;
	}

	@前提("申請日は {日付} である")
	public void submissionDateIs(LocalDate submittedOn) {
		this.submittedOn = submittedOn;
	}

	@もし("発生日 {日付}、金額 {金額}、領収書 {領収書} の申請を検証する")
	public void validatesSubmission(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		try {
			submissionPolicy.validate(amount, incurredOn, receiptAttached, submittedOn);
		} catch (ClaimRejectedException e) {
			context.setClaimRejected(e);
		}
	}
}
