package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.FindExpenseClaimCommand;
import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.FindExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.steps.common.StepValueConverter;

/**
 * FindExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/FindExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * 参照の前に、登録されている経費申請を読み直して記録する（「変わらない」の検証に使用する）。
 */
public class FindExpenseClaimInteractorTestSteps {

	/** テストの対象 */
	private final FindExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final ExpenseClaimRepository expenseClaimRepository;

	/** 参照した経費申請 */
	private ExpenseClaimResult foundClaim;

	public FindExpenseClaimInteractorTestSteps(FindExpenseClaimUseCase useCase, InteractorScenarioContext context,
			ExpenseClaimRepository expenseClaimRepository) {
		this.useCase = useCase;
		this.context = context;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@もし("経費申請を参照する")
	public void findsClaim() {
		find(context.claimId());
	}

	@もし("登録されていない経費申請を参照する")
	public void findsUnregisteredClaim() {
		find(ExpenseClaimId.generate());
	}

	/**
	 * 受け入れ基準の表示項目（識別子を除く）を照合する。
	 */
	@ならば("参照した経費申請は、次の内容である:")
	public void foundClaimIs(DataTable table) {
		Map<String, String> expected = table.asMap();
		assertThat(foundClaim).isNotNull();
		assertThat(expected.get("申請者")).isEqualTo("申請者");
		assertThat(foundClaim.applicantId()).isEqualTo(InteractorCommonSteps.APPLICANT_ID.value());
		assertThat(foundClaim.type()).isEqualTo(StepValueConverter.expenseType(expected.get("種別")).name());
		assertThat(foundClaim.amount()).isEqualTo(StepValueConverter.money(expected.get("金額")).value());
		assertThat(foundClaim.incurredOn()).isEqualTo(StepValueConverter.date(expected.get("発生日")));
		assertThat(foundClaim.description()).isEqualTo(expected.get("摘要"));
		assertThat(foundClaim.receiptAttached()).isEqualTo(StepValueConverter.receiptAttached(expected.get("領収書")));
		assertThat(foundClaim.status()).isEqualTo(StepValueConverter.claimStatus(expected.get("状態")).name());
		assertThat(foundClaim.approvalRoute()).isEqualTo(
				StepValueConverter.approvalRoute(expected.get("承認ルート")).roles().stream().map(Enum::name).toList());
		assertThat(foundClaim.nextApprover()).isEqualTo(StepValueConverter.approverRole(expected.get("次の承認者")).name());
	}

	@ならば("参照した経費申請の識別子は、申請した経費申請の識別子である")
	public void foundClaimIdIsSubmittedId() {
		assertThat(foundClaim.id()).isEqualTo(context.claimId().value());
	}

	private void find(ExpenseClaimId claimId) {
		context.setClaimBefore(expenseClaimRepository.findById(claimId).orElse(null));
		try {
			foundClaim = useCase.execute(new FindExpenseClaimCommand(claimId.value()));
		} catch (ExpenseClaimNotFoundException e) {
			context.setClaimNotFound(e);
		}
	}
}
