package jp.co.fullness.expense.domain.exception;

import jp.co.fullness.expense.domain.model.RejectionReason;

/**
 * 申請を受け付けない。申請または再申請の内容が、検証で受け付けられない。
 */
public class ClaimRejectedException extends RuntimeException {

	/** 受け付けない理由 */
	private final RejectionReason reason;

	public ClaimRejectedException(RejectionReason reason) {
		super(reason.message());
		this.reason = reason;
	}

	public RejectionReason reason() {
		return reason;
	}
}
