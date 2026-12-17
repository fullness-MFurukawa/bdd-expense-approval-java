package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.SettleExpenseClaimCommand;
import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.usecase.SettleExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * SettleExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/SettleExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * 精算の前に、登録されている経費申請を読み直して記録する（「変わらない」の検証に使用する）。
 */
public class SettleExpenseClaimInteractorTestSteps {

	/** テストの対象 */
	private final SettleExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final ExpenseClaimRepository expenseClaimRepository;

	public SettleExpenseClaimInteractorTestSteps(SettleExpenseClaimUseCase useCase,
			InteractorScenarioContext context, ExpenseClaimRepository expenseClaimRepository) {
		this.useCase = useCase;
		this.context = context;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@もし("{役割}が経費申請を精算する")
	public void approverSettles(ApproverRole role) {
		settle(context.claimId(), InteractorCommonSteps.OPERATORS.get(role));
	}

	@もし("申請者が経費申請を精算する")
	public void applicantSettles() {
		settle(context.claimId(), InteractorCommonSteps.APPLICANT_ID);
	}

	@もし("登録されていない社員が経費申請を精算する")
	public void unregisteredEmployeeSettles() {
		settle(context.claimId(), InteractorCommonSteps.UNREGISTERED_EMPLOYEE_ID);
	}

	@もし("経理が登録されていない経費申請を精算する")
	public void settlesUnregisteredClaim() {
		settle(ExpenseClaimId.generate(), InteractorCommonSteps.ACCOUNTING_STAFF_ID);
	}

	@ならば("精算は受け付けられる")
	public void settlementIsAccepted() {
		assertThat(context.operationNotAllowed()).isNull();
		assertThat(context.claimNotFound()).isNull();
	}

	@ならば("精算は受け付けられない")
	public void settlementIsNotAllowed() {
		assertThat(context.operationNotAllowed()).isNotNull();
	}

	private void settle(ExpenseClaimId claimId, EmployeeId operatorId) {
		context.setClaimBefore(expenseClaimRepository.findById(claimId).orElse(null));
		try {
			useCase.execute(new SettleExpenseClaimCommand(claimId.value(), operatorId.value()));
		} catch (OperationNotAllowedException e) {
			context.setOperationNotAllowed(e);
		} catch (ExpenseClaimNotFoundException e) {
			context.setClaimNotFound(e);
		}
	}
}
