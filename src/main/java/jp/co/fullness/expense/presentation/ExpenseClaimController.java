package jp.co.fullness.expense.presentation;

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
import jp.co.fullness.expense.application.usecase.ExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 申請 API（presentation.md「2. API」）。
 */
@RestController
@RequestMapping(ExpenseClaimController.BASE_PATH)
public class ExpenseClaimController {

	static final String BASE_PATH = "/api/expense-claims";
	/** 操作する社員の識別子を指定するヘッダー */
	static final String EMPLOYEE_ID_HEADER = "X-Employee-Id";

	private final ExpenseClaimUseCase useCase;

	public ExpenseClaimController(ExpenseClaimUseCase useCase) {
		this.useCase = useCase;
	}

	@PostMapping
	public ResponseEntity<ExpenseClaimResponse> submit(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@Valid @RequestBody ClaimContentRequest request) {
		ExpenseClaim claim = useCase.submit(new EmployeeId(employeeId), request.toContent());
		return ResponseEntity.created(URI.create(BASE_PATH + "/" + claim.id().value()))
				.body(ExpenseClaimResponse.from(claim));
	}

	@PostMapping("/{id}/approval")
	public ExpenseClaimResponse approve(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId, @PathVariable UUID id) {
		return ExpenseClaimResponse.from(useCase.approve(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}

	@PostMapping("/{id}/send-back")
	public ExpenseClaimResponse sendBack(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id) {
		return ExpenseClaimResponse.from(useCase.sendBack(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}

	@PostMapping("/{id}/resubmission")
	public ExpenseClaimResponse resubmit(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id, @Valid @RequestBody ClaimContentRequest request) {
		return ExpenseClaimResponse.from(
				useCase.resubmit(new ExpenseClaimId(id), new EmployeeId(employeeId), request.toContent()));
	}

	@GetMapping("/{id}")
	public ExpenseClaimResponse find(@PathVariable UUID id) {
		return ExpenseClaimResponse.from(useCase.find(new ExpenseClaimId(id)));
	}

	@PostMapping("/{id}/withdrawal")
	public ExpenseClaimResponse withdraw(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId,
			@PathVariable UUID id) {
		return ExpenseClaimResponse.from(useCase.withdraw(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}

	@PostMapping("/{id}/settlement")
	public ExpenseClaimResponse settle(@RequestHeader(EMPLOYEE_ID_HEADER) String employeeId, @PathVariable UUID id) {
		return ExpenseClaimResponse.from(useCase.settle(new ExpenseClaimId(id), new EmployeeId(employeeId)));
	}
}
