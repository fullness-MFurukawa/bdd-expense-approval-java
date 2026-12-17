package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.SendBackExpenseClaimCommand;
import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * SendBackExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/SendBackExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * 差戻しの前に、登録されている経費申請を読み直して記録する（「変わらない」の検証に使用する）。
 */
public class SendBackExpenseClaimInteractorTestSteps {

	/** テストの対象 */
	private final SendBackExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final ExpenseClaimRepository expenseClaimRepository;

	public SendBackExpenseClaimInteractorTestSteps(SendBackExpenseClaimUseCase useCase,
			InteractorScenarioContext context, ExpenseClaimRepository expenseClaimRepository) {
		this.useCase = useCase;
		this.context = context;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@もし("{役割}が経費申請を差し戻す")
	public void approverSendsBack(ApproverRole role) {
		sendBack(context.claimId(), InteractorCommonSteps.OPERATORS.get(role));
	}

	@もし("申請者が経費申請を差し戻す")
	public void applicantSendsBack() {
		sendBack(context.claimId(), InteractorCommonSteps.APPLICANT_ID);
	}

	@もし("登録されていない社員が経費申請を差し戻す")
	public void unregisteredEmployeeSendsBack() {
		sendBack(context.claimId(), InteractorCommonSteps.UNREGISTERED_EMPLOYEE_ID);
	}

	@もし("上長が登録されていない経費申請を差し戻す")
	public void sendsBackUnregisteredClaim() {
		sendBack(ExpenseClaimId.generate(), InteractorCommonSteps.SUPERVISOR_ID);
	}

	@ならば("差戻しは受け付けられる")
	public void sendBackIsAccepted() {
		assertThat(context.operationNotAllowed()).isNull();
		assertThat(context.claimNotFound()).isNull();
	}

	@ならば("差戻しは受け付けられない")
	public void sendBackIsNotAllowed() {
		assertThat(context.operationNotAllowed()).isNotNull();
	}

	private void sendBack(ExpenseClaimId claimId, EmployeeId operatorId) {
		context.setClaimBefore(expenseClaimRepository.findById(claimId).orElse(null));
		try {
			useCase.execute(new SendBackExpenseClaimCommand(claimId.value(), operatorId.value()));
		} catch (OperationNotAllowedException e) {
			context.setOperationNotAllowed(e);
		} catch (ExpenseClaimNotFoundException e) {
			context.setClaimNotFound(e);
		}
	}
}
