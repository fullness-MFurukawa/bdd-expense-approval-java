package jp.co.fullness.expense.steps.common;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;

/**
 * ステップ文と表に記述した値を、ドメインの値に変換する。
 *
 * <p>パラメータ型（{@link ParameterTypes}）と、表の値を変換するステップ定義の両方から使用する。
 * 単体テストと結合テストのどちらのステップ定義からも、同じ方法で呼び出す。
 *
 * <p>日本語の名称と列挙の値の対応は、対訳表（docs/shared/glossary.md）の「列挙の値」に従う。
 * 形式の誤りと不明な値は、{@link IllegalArgumentException} とする。
 */
public final class StepValueConverter {

	/** 「2027年9月15日」の形の日付 */
	private static final Pattern DATE = Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日");
	/** 「10,000円」の形の金額。カンマとマイナスの符号を許す */
	private static final Pattern MONEY = Pattern.compile("(-?[\\d,]+)円");
	/** 承認ルートと承認の記録の、役割の区切り */
	private static final String ROLE_SEPARATOR = "、";
	/** 承認の記録が無いことを表す値 */
	private static final String NONE = "なし";

	private static final Map<String, ExpenseType> EXPENSE_TYPES = Map.of(
			"交通費", ExpenseType.TRANSPORTATION,
			"会議費", ExpenseType.MEETING,
			"備品", ExpenseType.EQUIPMENT,
			"交際費", ExpenseType.ENTERTAINMENT);

	private static final Map<String, ApproverRole> APPROVER_ROLES = Map.of(
			"上長", ApproverRole.SUPERVISOR,
			"部門長", ApproverRole.DEPARTMENT_HEAD,
			"経理", ApproverRole.ACCOUNTING);

	private static final Map<String, ClaimStatus> CLAIM_STATUSES = Map.of(
			"承認待ち", ClaimStatus.PENDING_APPROVAL,
			"差戻し", ClaimStatus.RETURNED,
			"承認済み", ClaimStatus.APPROVED,
			"精算済み", ClaimStatus.SETTLED,
			"取下げ済み", ClaimStatus.WITHDRAWN);

	private static final Map<String, RejectionReason> REJECTION_REASONS = Map.of(
			"金額が下限に満たない", RejectionReason.AMOUNT_BELOW_MINIMUM,
			"発生日が未来の日付である", RejectionReason.INCURRED_DATE_IN_FUTURE,
			"申請期限を過ぎている", RejectionReason.DEADLINE_PASSED,
			"領収書が添付されていない", RejectionReason.RECEIPT_REQUIRED);

	private static final Map<String, Boolean> RECEIPT_ATTACHED = Map.of(
			"あり", true,
			"なし", false);

	private StepValueConverter() {
	}

	/**
	 * 「2027年9月15日」の形の日付を変換する。
	 */
	public static LocalDate date(String value) {
		Matcher m = match(DATE, value, "日付");
		return LocalDate.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
	}

	/**
	 * 「10,000円」の形の金額を変換する。
	 */
	public static Money money(String value) {
		Matcher m = match(MONEY, value, "金額");
		return new Money(Long.parseLong(m.group(1).replace(",", "")));
	}

	/**
	 * 経費の種別（交通費、会議費、備品、交際費）を変換する。
	 */
	public static ExpenseType expenseType(String value) {
		return lookup(EXPENSE_TYPES, value, "種別");
	}

	/**
	 * 承認者の役割（上長、部門長、経理）を変換する。
	 */
	public static ApproverRole approverRole(String value) {
		return lookup(APPROVER_ROLES, value, "役割");
	}

	/**
	 * 「上長、部門長、経理」の形の承認ルートを変換する。役割を承認の順序に並べ、読点で区切る。
	 */
	public static ApprovalRoute approvalRoute(String value) {
		return new ApprovalRoute(roles(value));
	}

	/**
	 * 「なし」、または「上長、部門長」の形の承認の記録を変換する。役割を承認の順序に並べ、読点で区切る。
	 */
	public static List<ApproverRole> approvedRoles(String value) {
		if (NONE.equals(value)) {
			return List.of();
		}
		return roles(value);
	}

	/**
	 * 経費申請の状態（承認待ち、差戻し、承認済み、精算済み、取下げ済み）を変換する。
	 */
	public static ClaimStatus claimStatus(String value) {
		return lookup(CLAIM_STATUSES, value, "状態");
	}

	/**
	 * 領収書の有無（あり、なし）を変換する。
	 */
	public static boolean receiptAttached(String value) {
		return lookup(RECEIPT_ATTACHED, value, "領収書の有無");
	}

	/**
	 * 受け付けない理由を変換する。
	 */
	public static RejectionReason rejectionReason(String value) {
		return lookup(REJECTION_REASONS, value, "受け付けない理由");
	}

	private static List<ApproverRole> roles(String value) {
		if (value == null) {
			throw new IllegalArgumentException("役割の並びが記述されていない");
		}
		return Arrays.stream(value.split(ROLE_SEPARATOR)).map(StepValueConverter::approverRole).toList();
	}

	private static Matcher match(Pattern pattern, String value, String item) {
		if (value == null) {
			throw new IllegalArgumentException(item + "が記述されていない");
		}
		Matcher m = pattern.matcher(value);
		if (!m.matches()) {
			throw new IllegalArgumentException(item + "の形式が正しくない: " + value);
		}
		return m;
	}

	private static <T> T lookup(Map<String, T> values, String value, String item) {
		T converted = value == null ? null : values.get(value);
		if (converted == null) {
			throw new IllegalArgumentException(item + "の値が正しくない: " + value);
		}
		return converted;
	}
}
