package jp.co.fullness.expense.presentation.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import jp.co.fullness.expense.shared.exception.InternalException;

/**
 * 例外を Problem Details（RFC 9457）に変換する（presentation.md「4. 失敗の応答」）。
 *
 * <p>ヘッダーの未指定と、読み取れない本文（規程にない種別など）は、継承元の処理で 400 になる。
 *
 * <p>システムの内部のエラー（InternalException）と、扱っていない例外は、500 とする。応答には、利用者に向けた
 * 固定の文面を含め、原因の詳細を含めない。原因はログに出力する（D-072、D-097）。
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	/** 申請を受け付けない場合の状態コード */
	private static final HttpStatusCode UNPROCESSABLE = HttpStatusCode.valueOf(422);

	/** システムの内部のエラーの応答に含める、利用者に向けた固定の文面（presentation.md「4. 失敗の応答」、D-097） */
	private static final String INTERNAL_SERVER_ERROR_DETAIL = "システムでエラーが発生したため、処理を完了できませんでした。";

	/**
	 * 申請を受け付けない：422。受け付けない理由と、通知する文面を含める。
	 * 文面は getMessage で、理由の名前は reasonName で取得し、RejectionReason を参照しない（D-096）。
	 */
	@ExceptionHandler(ClaimRejectedException.class)
	public ProblemDetail handleClaimRejected(ClaimRejectedException e) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(UNPROCESSABLE, e.getMessage());
		problem.setProperty("reason", e.reasonName());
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
	 * システムの内部のエラー：500。固定の文面を含め、原因の詳細は含めない。原因はログに出力する（D-072、D-097）。
	 */
	@ExceptionHandler(InternalException.class)
	public ProblemDetail handleInternal(InternalException e) {
		return internalServerError(e);
	}

	/**
	 * 扱っていない例外：500。システムの内部のエラーと同じ応答とする（D-072）。
	 * トランザクションの開始とコミットの際のエラーは、ここで扱う。
	 */
	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception e) {
		return internalServerError(e);
	}

	private ProblemDetail internalServerError(Exception e) {
		log.error("システムの内部のエラー", e);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_DETAIL);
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
