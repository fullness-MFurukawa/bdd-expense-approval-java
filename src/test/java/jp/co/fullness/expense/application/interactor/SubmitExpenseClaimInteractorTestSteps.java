package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.ClaimContent;
import jp.co.fullness.expense.application.command.SubmitExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.infrastructure.repository.ExpenseClaimJpaRepository;

/**
 * SubmitExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/SubmitExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * シナリオに記述のない項目には、申請が受け付けられる値を与える。
 */
public class SubmitExpenseClaimInteractorTestSteps {

	private static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;
	private static final String DEFAULT_DESCRIPTION = InteractorCommonSteps.DEFAULT_DESCRIPTION;
	private static final boolean DEFAULT_RECEIPT_ATTACHED = true;

	/** テストの対象 */
	private final SubmitExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final Clock clock;
	private final ExpenseClaimRepository expenseClaimRepository;
	private final ExpenseClaimJpaRepository expenseClaimJpaRepository;

	/** 申請した経費申請の内容 */
	private ClaimContent submittedContent;
	/** 申請を受け付けなかった例外 */
	private ClaimRejectedException claimRejected;

	public SubmitExpenseClaimInteractorTestSteps(SubmitExpenseClaimUseCase useCase, InteractorScenarioContext context,
			Clock clock, ExpenseClaimRepository expenseClaimRepository,
			ExpenseClaimJpaRepository expenseClaimJpaRepository) {
		this.useCase = useCase;
		this.context = context;
		this.clock = clock;
		this.expenseClaimRepository = expenseClaimRepository;
		this.expenseClaimJpaRepository = expenseClaimJpaRepository;
	}

	@もし("申請者が {金額} の {種別} を申請する")
	public void applicantSubmits(Money amount, ExpenseType type) {
		submit(InteractorCommonSteps.APPLICANT_ID,
				new ClaimContent(type.name(), amount.value(), LocalDate.now(clock), DEFAULT_DESCRIPTION,
						DEFAULT_RECEIPT_ATTACHED));
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する")
	public void applicantSubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		submit(InteractorCommonSteps.APPLICANT_ID,
				new ClaimContent(DEFAULT_TYPE.name(), amount.value(), incurredOn, DEFAULT_DESCRIPTION, receiptAttached));
	}

	@もし("登録されていない社員が {金額} の {種別} を申請する")
	public void unregisteredEmployeeSubmits(Money amount, ExpenseType type) {
		submit(InteractorCommonSteps.UNREGISTERED_EMPLOYEE_ID,
				new ClaimContent(type.name(), amount.value(), LocalDate.now(clock), DEFAULT_DESCRIPTION,
						DEFAULT_RECEIPT_ATTACHED));
	}

	@ならば("申請は受け付けられる")
	public void submissionIsAccepted() {
		assertThat(claimRejected).isNull();
		assertThat(context.operationNotAllowed()).isNull();
		assertThat(context.claimId()).isNotNull();
	}

	@ならば("申請は{受け付けない理由}ため受け付けられない")
	public void submissionIsRejectedBecause(RejectionReason reason) {
		assertThat(claimRejected).isNotNull();
		assertThat(claimRejected.reason()).isEqualTo(reason);
	}

	@ならば("登録されている経費申請の申請者と内容は、申請したとおりである")
	public void registeredClaimMatchesSubmission() {
		ExpenseClaim claim = expenseClaimRepository.findById(context.claimId()).orElseThrow();
		assertThat(claim.applicantId()).isEqualTo(InteractorCommonSteps.APPLICANT_ID);
		assertThat(claim.type().name()).isEqualTo(submittedContent.type());
		assertThat(claim.amount().value()).isEqualTo(submittedContent.amount());
		assertThat(claim.incurredOn()).isEqualTo(submittedContent.incurredOn());
		assertThat(claim.description()).isEqualTo(submittedContent.description());
		assertThat(claim.receiptAttached()).isEqualTo(submittedContent.receiptAttached());
	}

	@ならば("経費申請は登録されない")
	public void claimIsNotRegistered() {
		assertThat(expenseClaimJpaRepository.count()).isZero();
	}

	private void submit(EmployeeId operatorId, ClaimContent content) {
		submittedContent = content;
		try {
			ExpenseClaimResult result = useCase.execute(new SubmitExpenseClaimCommand(operatorId.value(), content));
			context.setClaimId(new ExpenseClaimId(result.id()));
		} catch (ClaimRejectedException e) {
			claimRejected = e;
		} catch (OperationNotAllowedException e) {
			context.setOperationNotAllowed(e);
		}
	}
}
