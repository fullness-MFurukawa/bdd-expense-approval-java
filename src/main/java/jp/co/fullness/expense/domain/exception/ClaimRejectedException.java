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

	/**
	 * 受け付けない理由の名前（列挙の値の名前）を返す。
	 *
	 * <p>プレゼンテーション層が、受け付けない理由（{@link RejectionReason}）を参照せずに、
	 * 失敗の応答に理由の名前を含めるために使用する（D-096）。通知する文面は、{@link #getMessage()} で取得する。
	 *
	 * @return 受け付けない理由の名前
	 */
	public String reasonName() {
		return reason.name();
	}
}
