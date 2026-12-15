package jp.co.fullness.expense.presentation.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.FindExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.ResubmitExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SettleExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.WithdrawExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.presentation.request.ClaimContentRequest;
import jp.co.fullness.expense.presentation.response.ExpenseClaimResponse;

/**
 * 申請 API（presentation.md「2. API」）。OpenAPI の説明は、ExpenseClaimApi に記述する（D-074）。
 */
@RestController
@RequestMapping(ExpenseClaimController.BASE_PATH)
public class ExpenseClaimController implements ExpenseClaimApi {

	static final String BASE_PATH = "/api/expense-claims";
	/** 操作する社員の識別子を指定するヘッダー */
	static final String EMPLOYEE_ID_HEADER = "X-Employee-Id";

	private final SubmitExpenseClaimUseCase submitUseCase;
	private final ApproveExpenseClaimUseCase approveUseCase;
	private final SendBackExpenseClaimUseCase sendBackUseCase;
	private final ResubmitExpenseClaimUseCase resubmitUseCase;
	private final FindExpenseClaimUseCase findUseCase;
	private final WithdrawExpenseClaimUseCase withdrawUseCase;
	private final SettleExpenseClaimUseCase settleUseCase;

	public ExpenseClaimController(SubmitExpenseClaimUseCase submitUseCase, ApproveExpenseClaimUseCase approveUseCase,
			SendBackExpenseClaimUseCase sendBackUseCase, ResubmitExpenseClaimUseCase resubmitUseCase,
			FindExpenseClaimUseCase findUseCase, WithdrawExpenseClaimUseCase withdrawUseCase,
			SettleExpenseClaimUseCase settleUseCase) {
		this.submitUseCase = submitUseCase;
		this.approveUseCase = approveUseCase;
		this.sendBackUseCase = sendBackUseCase;
		this.resubmitUseCase = resubmitUseCase;
		this.findUseCase = findUseCase;
		this.withdrawUseCase = withdrawUseCase;
		this.settleUseCase = settleUseCase;
	}

	@Override
	@PostMapping
	public ResponseEntity<ExpenseClaimResponse> submit(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@Valid @RequestBody ClaimContentRequest request) {
		ExpenseClaim claim = submitUseCase.execute(new EmployeeId(employeeId), request.toContent());
		return ResponseEntity.created(URI.create(BASE_PATH + "/" + claim.id().value()))
				.body(ExpenseClaimResponse.from(claim));
	}

	@Override
	@PostMapping("/{id}/approval")
	public ExpenseClaimResponse approve(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId, @PathVariable UUID id) {
		return ExpenseClaimResponse.from(approveUseCase.execute(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}

	@Override
	@PostMapping("/{id}/send-back")
	public ExpenseClaimResponse sendBack(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id) {
		return ExpenseClaimResponse.from(sendBackUseCase.execute(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}

	@Override
	@PostMapping("/{id}/resubmission")
	public ExpenseClaimResponse resubmit(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id, @Valid @RequestBody ClaimContentRequest request) {
		return ExpenseClaimResponse.from(
				resubmitUseCase.execute(new ExpenseClaimId(id), new EmployeeId(employeeId), request.toContent()));
	}

	@Override
	@GetMapping("/{id}")
	public ExpenseClaimResponse find(@PathVariable UUID id) {
		return ExpenseClaimResponse.from(findUseCase.execute(new ExpenseClaimId(id)));
	}

	@Override
	@PostMapping("/{id}/withdrawal")
	public ExpenseClaimResponse withdraw(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id) {
		return ExpenseClaimResponse.from(withdrawUseCase.execute(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}

	@Override
	@PostMapping("/{id}/settlement")
	public ExpenseClaimResponse settle(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId, @PathVariable UUID id) {
		return ExpenseClaimResponse.from(settleUseCase.execute(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}
}
