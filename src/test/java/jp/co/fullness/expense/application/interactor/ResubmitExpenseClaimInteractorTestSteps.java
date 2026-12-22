package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.ClaimContent;
import jp.co.fullness.expense.application.command.ResubmitExpenseClaimCommand;
import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.usecase.ResubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.steps.common.StepValueConverter;

/**
 * ResubmitExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/ResubmitExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * シナリオに記述のない項目には、再申請が受け付けられる値を与える。
 * 再申請の前に、登録されている経費申請を読み直して記録する（「変わらない」の検証に使用する）。
 */
public class ResubmitExpenseClaimInteractorTestSteps {

	private static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;
	private static final boolean DEFAULT_RECEIPT_ATTACHED = true;
	/** 申請者でない社員（登録されている社員） */
	private static final EmployeeId NON_APPLICANT_ID = InteractorCommonSteps.SUPERVISOR_ID;

	/** テストの対象 */
	private final ResubmitExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final Clock clock;
	private final ExpenseClaimRepository expenseClaimRepository;

	/** 再申請した経費申請の内容 */
	private ClaimContent resubmittedContent;
	/** 再申請を受け付けなかった例外 */
	private ClaimRejectedException claimRejected;

	public ResubmitExpenseClaimInteractorTestSteps(ResubmitExpenseClaimUseCase useCase,
			InteractorScenarioContext context, Clock clock, ExpenseClaimRepository expenseClaimRepository) {
		this.useCase = useCase;
		this.context = context;
		this.clock = clock;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@もし("申請者が {金額} の {種別} で再申請する")
	public void applicantResubmits(Money amount, ExpenseType type) {
		resubmit(context.claimId(), InteractorCommonSteps.APPLICANT_ID, content(amount, type));
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する")
	public void applicantResubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		resubmit(context.claimId(), InteractorCommonSteps.APPLICANT_ID, new ClaimContent(DEFAULT_TYPE.name(),
				amount.value(), incurredOn, InteractorCommonSteps.DEFAULT_DESCRIPTION, receiptAttached));
	}

	@もし("申請者が次の内容で再申請する:")
	public void applicantResubmitsWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		resubmit(context.claimId(), InteractorCommonSteps.APPLICANT_ID, new ClaimContent(
				StepValueConverter.expenseType(values.get("種別")).name(),
				StepValueConverter.money(values.get("金額")).value(),
				StepValueConverter.date(values.get("発生日")),
				values.get("摘要"),
				StepValueConverter.receiptAttached(values.get("領収書"))));
	}

	@もし("申請者でない社員が {金額} の {種別} で再申請する")
	public void nonApplicantResubmits(Money amount, ExpenseType type) {
		resubmit(context.claimId(), NON_APPLICANT_ID, content(amount, type));
	}

	@もし("登録されていない社員が {金額} の {種別} で再申請する")
	public void unregisteredEmployeeResubmits(Money amount, ExpenseType type) {
		resubmit(context.claimId(), InteractorCommonSteps.UNREGISTERED_EMPLOYEE_ID, content(amount, type));
	}

	@もし("申請者が登録されていない経費申請を再申請する")
	public void resubmitsUnregisteredClaim() {
		resubmit(ExpenseClaimId.generate(), InteractorCommonSteps.APPLICANT_ID,
				content(InteractorCommonSteps.DEFAULT_AMOUNT, DEFAULT_TYPE));
	}

	@ならば("再申請は受け付けられる")
	public void resubmissionIsAccepted() {
		assertThat(claimRejected).isNull();
		assertThat(context.operationNotAllowed()).isNull();
		assertThat(context.claimNotFound()).isNull();
	}

	@ならば("再申請は受け付けられない")
	public void resubmissionIsNotAllowed() {
		assertThat(context.operationNotAllowed()).isNotNull();
	}

	@ならば("再申請は{受け付けない理由}ため受け付けられない")
	public void resubmissionIsRejectedBecause(RejectionReason reason) {
		assertThat(claimRejected).isNotNull();
		assertThat(claimRejected.reason()).isEqualTo(reason);
	}

	@ならば("登録されている経費申請の内容は、再申請したとおりである")
	public void registeredClaimMatchesResubmission() {
		ExpenseClaim claim = registeredClaim();
		assertThat(claim.applicantId()).isEqualTo(InteractorCommonSteps.APPLICANT_ID);
		assertThat(claim.type().name()).isEqualTo(resubmittedContent.type());
		assertThat(claim.amount().value()).isEqualTo(resubmittedContent.amount());
		assertThat(claim.incurredOn()).isEqualTo(resubmittedContent.incurredOn());
		assertThat(claim.description()).isEqualTo(resubmittedContent.description());
		assertThat(claim.receiptAttached()).isEqualTo(resubmittedContent.receiptAttached());
	}

	@ならば("登録されている経費申請の承認の記録はない")
	public void registeredClaimHasNoApprovals() {
		assertThat(registeredClaim().approvedRoles()).isEmpty();
	}

	private ClaimContent content(Money amount, ExpenseType type) {
		return new ClaimContent(type.name(), amount.value(), LocalDate.now(clock),
				InteractorCommonSteps.DEFAULT_DESCRIPTION, DEFAULT_RECEIPT_ATTACHED);
	}

	private ExpenseClaim registeredClaim() {
		return expenseClaimRepository.findById(context.claimId()).orElseThrow();
	}

	private void resubmit(ExpenseClaimId claimId, EmployeeId operatorId, ClaimContent content) {
		resubmittedContent = content;
		context.setClaimBefore(expenseClaimRepository.findById(claimId).orElse(null));
		try {
			useCase.execute(new ResubmitExpenseClaimCommand(claimId.value(), operatorId.value(), content));
		} catch (OperationNotAllowedException e) {
			context.setOperationNotAllowed(e);
		} catch (ExpenseClaimNotFoundException e) {
			context.setClaimNotFound(e);
		} catch (ClaimRejectedException e) {
			claimRejected = e;
		}
	}
}
