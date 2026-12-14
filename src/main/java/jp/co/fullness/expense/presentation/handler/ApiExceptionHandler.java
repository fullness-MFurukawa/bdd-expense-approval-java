package jp.co.fullness.expense.presentation.handler;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jp.co.fullness.expense.application.exception.ExpenseClaimNotFoundException;
import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;

/**
 * 例外を Problem Details（RFC 9457）に変換する（presentation.md「4. 失敗の応答」）。
 *
 * <p>ヘッダーの未指定と、読み取れない本文（規程にない種別など）は、継承元の処理で 400 になる。
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	/** 申請を受け付けない場合の状態コード */
	private static final HttpStatusCode UNPROCESSABLE = HttpStatusCode.valueOf(422);

	/**
	 * 申請を受け付けない：422。受け付けない理由と、通知する文面を含める。
	 */
	@ExceptionHandler(ClaimRejectedException.class)
	public ProblemDetail handleClaimRejected(ClaimRejectedException e) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(UNPROCESSABLE, e.reason().message());
		problem.setProperty("reason", e.reason().name());
		return problem;
	}

	/**
	 * 操作を受け付けない：409。文面は含めない。
	 */
	@ExceptionHandler(OperationNotAllowedException.class)
	public ProblemDetail handleOperationNotAllowed(OperationNotAllowedException e) {
		return ProblemDetail.forStatus(HttpStatus.CONFLICT);
	}

	/**
	 * 経費申請が存在しない：404。
	 */
	@ExceptionHandler(ExpenseClaimNotFoundException.class)
	public ProblemDetail handleNotFound(ExpenseClaimNotFoundException e) {
		return ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
	}

	/**
	 * 経費申請の識別子の形式が誤っている場合は、存在しない経費申請として 404 とする（D-050）。
	 */
	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		if (ex instanceof MethodArgumentTypeMismatchException) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ProblemDetail.forStatus(HttpStatus.NOT_FOUND));
		}
		return super.handleTypeMismatch(ex, headers, status, request);
	}
}
