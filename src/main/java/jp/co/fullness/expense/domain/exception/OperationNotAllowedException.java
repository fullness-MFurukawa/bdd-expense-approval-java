package jp.co.fullness.expense.domain.exception;

/**
 * 操作を受け付けない。操作そのものが許可されない（次の承認者でない、状態が異なる、申請者本人でない）。
 *
 * <p>文面は保持しない。
 */
public class OperationNotAllowedException extends RuntimeException {

	public OperationNotAllowedException() {
		super();
	}
}
