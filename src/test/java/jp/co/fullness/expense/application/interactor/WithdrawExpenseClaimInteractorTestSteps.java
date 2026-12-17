package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.WithdrawExpenseClaimCommand;
import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.usecase.WithdrawExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * WithdrawExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/WithdrawExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * 取下げの前に、登録されている経費申請を読み直して記録する（「変わらない」の検証に使用する）。
 */
public class WithdrawExpenseClaimInteractorTestSteps {

	/** 申請者でない社員（登録されている社員） */
	private static final EmployeeId NON_APPLICANT_ID = InteractorCommonSteps.SUPERVISOR_ID;

	/** テストの対象 */
	private final WithdrawExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final ExpenseClaimRepository expenseClaimRepository;

	public WithdrawExpenseClaimInteractorTestSteps(WithdrawExpenseClaimUseCase useCase,
			InteractorScenarioContext context, ExpenseClaimRepository expenseClaimRepository) {
		this.useCase = useCase;
		this.context = context;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@もし("申請者が経費申請を取り下げる")
	public void applicantWithdraws() {
		withdraw(context.claimId(), InteractorCommonSteps.APPLICANT_ID);
	}

	@もし("申請者でない社員が経費申請を取り下げる")
	public void nonApplicantWithdraws() {
		withdraw(context.claimId(), NON_APPLICANT_ID);
	}

	@もし("登録されていない社員が経費申請を取り下げる")
	public void unregisteredEmployeeWithdraws() {
		withdraw(context.claimId(), InteractorCommonSteps.UNREGISTERED_EMPLOYEE_ID);
	}

	@もし("申請者が登録されていない経費申請を取り下げる")
	public void withdrawsUnregisteredClaim() {
		withdraw(ExpenseClaimId.generate(), InteractorCommonSteps.APPLICANT_ID);
	}

	@ならば("取り下げは受け付けられる")
	public void withdrawalIsAccepted() {
		assertThat(context.operationNotAllowed()).isNull();
		assertThat(context.claimNotFound()).isNull();
	}

	@ならば("取り下げは受け付けられない")
	public void withdrawalIsNotAllowed() {
		assertThat(context.operationNotAllowed()).isNotNull();
	}

	private void withdraw(ExpenseClaimId claimId, EmployeeId operatorId) {
		context.setClaimBefore(expenseClaimRepository.findById(claimId).orElse(null));
		try {
			useCase.execute(new WithdrawExpenseClaimCommand(claimId.value(), operatorId.value()));
		} catch (OperationNotAllowedException e) {
			context.setOperationNotAllowed(e);
		} catch (ExpenseClaimNotFoundException e) {
			context.setClaimNotFound(e);
		}
	}
}
