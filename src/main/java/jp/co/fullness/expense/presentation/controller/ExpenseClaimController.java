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
import jp.co.fullness.expense.application.command.ApproveExpenseClaimCommand;
import jp.co.fullness.expense.application.command.FindExpenseClaimCommand;
import jp.co.fullness.expense.application.command.ResubmitExpenseClaimCommand;
import jp.co.fullness.expense.application.command.SendBackExpenseClaimCommand;
import jp.co.fullness.expense.application.command.SettleExpenseClaimCommand;
import jp.co.fullness.expense.application.command.SubmitExpenseClaimCommand;
import jp.co.fullness.expense.application.command.WithdrawExpenseClaimCommand;
import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.FindExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.ResubmitExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SettleExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.WithdrawExpenseClaimUseCase;
import jp.co.fullness.expense.presentation.adapter.ClaimContentRequestAdapter;
import jp.co.fullness.expense.presentation.adapter.ExpenseClaimResponseAdapter;
import jp.co.fullness.expense.presentation.request.ClaimContentRequest;
import jp.co.fullness.expense.presentation.response.ExpenseClaimResponse;

/**
 * 申請 API（presentation.md「2. API」）。OpenAPI の説明は、ExpenseClaimApi に記述する（D-074）。
 *
 * <p>要求の本文は ClaimContentRequestAdapter で Command の経費申請の内容に変換し、ヘッダーとパスの値と合わせて
 * Command を作成する。ユースケースの結果は ExpenseClaimResponseAdapter で応答の本文に変換する（D-096）。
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
	private final ClaimContentRequestAdapter requestAdapter;
	private final ExpenseClaimResponseAdapter responseAdapter;

	public ExpenseClaimController(SubmitExpenseClaimUseCase submitUseCase, ApproveExpenseClaimUseCase approveUseCase,
			SendBackExpenseClaimUseCase sendBackUseCase, ResubmitExpenseClaimUseCase resubmitUseCase,
			FindExpenseClaimUseCase findUseCase, WithdrawExpenseClaimUseCase withdrawUseCase,
			SettleExpenseClaimUseCase settleUseCase, ClaimContentRequestAdapter requestAdapter,
			ExpenseClaimResponseAdapter responseAdapter) {
		this.submitUseCase = submitUseCase;
		this.approveUseCase = approveUseCase;
		this.sendBackUseCase = sendBackUseCase;
		this.resubmitUseCase = resubmitUseCase;
		this.findUseCase = findUseCase;
		this.withdrawUseCase = withdrawUseCase;
		this.settleUseCase = settleUseCase;
		this.requestAdapter = requestAdapter;
		this.responseAdapter = responseAdapter;
	}

	@Override
	@PostMapping
	public ResponseEntity<ExpenseClaimResponse> submit(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@Valid @RequestBody ClaimContentRequest request) {
		ExpenseClaimResult result = submitUseCase.execute(
				new SubmitExpenseClaimCommand(employeeId, requestAdapter.convert(request)));
		return ResponseEntity.created(URI.create(BASE_PATH + "/" + result.id()))
				.body(responseAdapter.convert(result));
	}

	@Override
	@PostMapping("/{id}/approval")
	public ExpenseClaimResponse approve(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId, @PathVariable UUID id) {
		return responseAdapter.convert(approveUseCase.execute(new ApproveExpenseClaimCommand(id, employeeId)));
	}

	@Override
	@PostMapping("/{id}/send-back")
	public ExpenseClaimResponse sendBack(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id) {
		return responseAdapter.convert(sendBackUseCase.execute(new SendBackExpenseClaimCommand(id, employeeId)));
	}

	@Override
	@PostMapping("/{id}/resubmission")
	public ExpenseClaimResponse resubmit(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id, @Valid @RequestBody ClaimContentRequest request) {
		return responseAdapter.convert(
				resubmitUseCase.execute(new ResubmitExpenseClaimCommand(id, employeeId, requestAdapter.convert(request))));
	}

	@Override
	@GetMapping("/{id}")
	public ExpenseClaimResponse find(@PathVariable UUID id) {
		return responseAdapter.convert(findUseCase.execute(new FindExpenseClaimCommand(id)));
	}

	@Override
	@PostMapping("/{id}/withdrawal")
	public ExpenseClaimResponse withdraw(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id) {
		return responseAdapter.convert(withdrawUseCase.execute(new WithdrawExpenseClaimCommand(id, employeeId)));
	}

	@Override
	@PostMapping("/{id}/settlement")
	public ExpenseClaimResponse settle(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId, @PathVariable UUID id) {
		return responseAdapter.convert(settleUseCase.execute(new SettleExpenseClaimCommand(id, employeeId)));
	}
}
