package jp.co.fullness.expense.application.interactor;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import jp.co.fullness.expense.application.command.ApproveExpenseClaimCommand;
import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;

/**
 * ApproveExpenseClaimInteractor の結合テストのステップ定義
 * （features/application/interactor/ApproveExpenseClaimInteractor.feature）。
 *
 * <p>業務の規則は記述しない。ユースケースの呼び出しと、結果の検証だけを行う。
 * 承認の前に、登録されている経費申請を読み直して記録する（「変わらない」と「承認が加わる」の検証に使用する）。
 */
public class ApproveExpenseClaimInteractorTestSteps {

	/** テストの対象 */
	private final ApproveExpenseClaimUseCase useCase;
	private final InteractorScenarioContext context;
	private final ExpenseClaimRepository expenseClaimRepository;

	public ApproveExpenseClaimInteractorTestSteps(ApproveExpenseClaimUseCase useCase,
			InteractorScenarioContext context, ExpenseClaimRepository expenseClaimRepository) {
		this.useCase = useCase;
		this.context = context;
		this.expenseClaimRepository = expenseClaimRepository;
	}

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		approve(context.claimId(), InteractorCommonSteps.OPERATORS.get(role));
	}

	@もし("申請者が経費申請を承認する")
	public void applicantApproves() {
		approve(context.claimId(), InteractorCommonSteps.APPLICANT_ID);
	}

	@もし("登録されていない社員が経費申請を承認する")
	public void unregisteredEmployeeApproves() {
		approve(context.claimId(), InteractorCommonSteps.UNREGISTERED_EMPLOYEE_ID);
	}

	@もし("上長が登録されていない経費申請を承認する")
	public void approvesUnregisteredClaim() {
		approve(ExpenseClaimId.generate(), InteractorCommonSteps.SUPERVISOR_ID);
	}

	@ならば("承認は受け付けられる")
	public void approvalIsAccepted() {
		assertThat(context.operationNotAllowed()).isNull();
		assertThat(context.claimNotFound()).isNull();
	}

	@ならば("承認は受け付けられない")
	public void approvalIsNotAllowed() {
		assertThat(context.operationNotAllowed()).isNotNull();
	}

	private void approve(ExpenseClaimId claimId, EmployeeId operatorId) {
		context.setClaimBefore(expenseClaimRepository.findById(claimId).orElse(null));
		try {
			useCase.execute(new ApproveExpenseClaimCommand(claimId.value(), operatorId.value()));
		} catch (OperationNotAllowedException e) {
			context.setOperationNotAllowed(e);
		} catch (ExpenseClaimNotFoundException e) {
			context.setClaimNotFound(e);
		}
	}
}
