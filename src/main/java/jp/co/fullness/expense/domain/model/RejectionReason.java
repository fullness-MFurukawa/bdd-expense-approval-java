package jp.co.fullness.expense.domain.model;

/**
 * 受け付けない理由。申請の検証で受け付けない理由と、通知する文面を保持する。
 *
 * <p>文面は、要件定義の受け入れ基準（REQ-1-E1 から REQ-1-E4）と一字一句一致させる。
 */
public enum RejectionReason {
	/** 金額が下限に満たない（REQ-1-E1） */
	AMOUNT_BELOW_MINIMUM("金額は1円以上で入力してください。"),
	/** 発生日が未来の日付である（REQ-1-E4） */
	INCURRED_DATE_IN_FUTURE("発生日に未来の日付は指定できません。"),
	/** 申請期限を過ぎている（REQ-1-E3） */
	DEADLINE_PASSED("発生日から30日を過ぎた経費は申請できません。"),
	/** 領収書が添付されていない（REQ-1-E2） */
	RECEIPT_REQUIRED("5,000円を超える経費の申請には、領収書の添付が必要です。");

	/** 文面 */
	private final String message;

	RejectionReason(String message) {
		this.message = message;
	}

	/**
	 * 通知する文面を返す。
	 */
	public String message() {
		return message;
	}
}
