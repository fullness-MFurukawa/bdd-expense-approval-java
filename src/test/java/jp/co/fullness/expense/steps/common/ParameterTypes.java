package jp.co.fullness.expense.steps.common;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;

import io.cucumber.java.ParameterType;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;

/**
 * ステップ文のパラメータ型。ドメイン層と申請 API のステップ定義で共通に使用する。
 *
 * <p>日本語の名称と列挙の値の対応は、対訳表（docs/shared/glossary.md）の「列挙の値」に従う。
 */
public class ParameterTypes {

	private static final Map<String, ExpenseType> EXPENSE_TYPES = Map.of(
			"交通費", ExpenseType.TRANSPORTATION,
			"会議費", ExpenseType.MEETING,
			"備品", ExpenseType.EQUIPMENT,
			"交際費", ExpenseType.ENTERTAINMENT);

	private static final Map<String, ApproverRole> APPROVER_ROLES = Map.of(
			"上長", ApproverRole.SUPERVISOR,
			"部門長", ApproverRole.DEPARTMENT_HEAD,
			"経理", ApproverRole.ACCOUNTING);

	private static final Map<String, RejectionReason> REJECTION_REASONS = Map.of(
			"金額が下限に満たない", RejectionReason.AMOUNT_BELOW_MINIMUM,
			"発生日が未来の日付である", RejectionReason.INCURRED_DATE_IN_FUTURE,
			"申請期限を過ぎている", RejectionReason.DEADLINE_PASSED,
			"領収書が添付されていない", RejectionReason.RECEIPT_REQUIRED);

	/**
	 * 「2027年9月15日」の形の日付を変換する。
	 */
	@ParameterType(name = "日付", value = "(\\d{4})年(\\d{1,2})月(\\d{1,2})日")
	public LocalDate date(String year, String month, String day) {
		return LocalDate.of(Integer.parseInt(year), Integer.parseInt(month), Integer.parseInt(day));
	}

	/**
	 * 「10,000円」の形の金額を変換する。カンマとマイナスの符号を許す。
	 */
	@ParameterType(name = "金額", value = "(-?[\\d,]+)円")
	public Money money(String amount) {
		return new Money(Long.parseLong(amount.replace(",", "")));
	}

	/**
	 * 経費の種別を変換する。
	 */
	@ParameterType(name = "種別", value = "交通費|会議費|備品|交際費")
	public ExpenseType expenseType(String name) {
		return EXPENSE_TYPES.get(name);
	}

	/**
	 * 承認者の役割を変換する。
	 */
	@ParameterType(name = "役割", value = "上長|部門長|経理")
	public ApproverRole approverRole(String name) {
		return APPROVER_ROLES.get(name);
	}

	/**
	 * 「上長、部門長、経理」の形の承認ルートを変換する。役割を承認の順序に並べ、読点で区切る。
	 */
	@ParameterType(name = "承認ルート", value = "(?:上長|部門長|経理)(?:、(?:上長|部門長|経理))*")
	public ApprovalRoute approvalRoute(String names) {
		return new ApprovalRoute(Arrays.stream(names.split("、")).map(APPROVER_ROLES::get).toList());
	}

	/**
	 * 領収書の有無（あり、なし）を変換する。
	 */
	@ParameterType(name = "領収書", value = "あり|なし")
	public Boolean receiptAttached(String value) {
		return "あり".equals(value);
	}

	/**
	 * 受け付けない理由を変換する。
	 */
	@ParameterType(name = "受け付けない理由", value = "金額が下限に満たない|発生日が未来の日付である|申請期限を過ぎている|領収書が添付されていない")
	public RejectionReason rejectionReason(String name) {
		return REJECTION_REASONS.get(name);
	}

	/**
	 * 「」で囲んだ文面を変換する。「」の中だけを返す。
	 */
	@ParameterType(name = "文面", value = "「([^」]*)」")
	public String message(String message) {
		return message;
	}

	/**
	 * シナリオで使用する経理部門の担当者（担当者A、担当者B など）を変換する。文字列のまま返す。
	 */
	@ParameterType(name = "担当者", value = "担当者[A-Z]")
	public String accountingStaff(String name) {
		return name;
	}

	/**
	 * 経費申請の内容の入力項目を変換する。文字列のまま返す。
	 */
	@ParameterType(name = "入力項目", value = "種別|金額|発生日|摘要|領収書の有無")
	public String inputItem(String name) {
		return name;
	}
}
