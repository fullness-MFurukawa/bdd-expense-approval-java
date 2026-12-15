package jp.co.fullness.expense.domain.exception;

/**
 * システムの内部のエラー。データベースへのアクセスの失敗や、データの不整合を表す（D-072）。
 *
 * <p>業務上の失敗（{@link ClaimRejectedException}、{@link OperationNotAllowedException}）とは区別する。
 * メッセージは開発者向けであり、応答には含めない。
 */
public class InternalException extends RuntimeException {

	public InternalException(String message) {
		super(message);
	}

	public InternalException(String message, Throwable cause) {
		super(message, cause);
	}
}
