package jp.co.fullness.expense.steps.common;

import java.time.LocalDate;
import java.util.List;

import io.cucumber.java.ParameterType;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;

/**
 * ステップ文のパラメータ型。単体テストと結合テストのステップ定義で共通に使用する。
 *
 * <p>各起動クラスは、glue に {@code jp.co.fullness.expense.steps.common} を加えて、このクラスを読み込む。
 * パラメータ型は、ステップ文から値を取り出すだけとし、ドメインの値への変換は {@link StepValueConverter} に任せる。
 * 表の値を変換するステップ定義も、同じ {@link StepValueConverter} を呼び出す。
 */
public class ParameterTypes {

	/**
	 * 「2027年9月15日」の形の日付を変換する。
	 */
	@ParameterType(name = "日付", value = "\\d{4}年\\d{1,2}月\\d{1,2}日")
	public LocalDate date(String value) {
		return StepValueConverter.date(value);
	}

	/**
	 * 「10,000円」の形の金額を変換する。カンマとマイナスの符号を許す。
	 */
	@ParameterType(name = "金額", value = "-?[\\d,]+円")
	public Money money(String value) {
		return StepValueConverter.money(value);
	}

	/**
	 * 経費の種別を変換する。
	 */
	@ParameterType(name = "種別", value = "交通費|会議費|備品|交際費")
	public ExpenseType expenseType(String value) {
		return StepValueConverter.expenseType(value);
	}

	/**
	 * 承認者の役割を変換する。
	 */
	@ParameterType(name = "役割", value = "上長|部門長|経理")
	public ApproverRole approverRole(String value) {
		return StepValueConverter.approverRole(value);
	}

	/**
	 * 「上長、部門長、経理」の形の承認ルートを変換する。役割を承認の順序に並べ、読点で区切る。
	 */
	@ParameterType(name = "承認ルート", value = "(?:上長|部門長|経理)(?:、(?:上長|部門長|経理))*")
	public ApprovalRoute approvalRoute(String value) {
		return StepValueConverter.approvalRoute(value);
	}

	/**
	 * 「なし」、または「上長、部門長」の形の承認の記録を変換する。役割を承認の順序に並べ、読点で区切る。
	 */
	@ParameterType(name = "承認の記録", value = "なし|(?:上長|部門長|経理)(?:、(?:上長|部門長|経理))*")
	public List<ApproverRole> approvedRoles(String value) {
		return StepValueConverter.approvedRoles(value);
	}

	/**
	 * 経費申請の状態を変換する。
	 */
	@ParameterType(name = "状態", value = "承認待ち|差戻し|承認済み|精算済み|取下げ済み")
	public ClaimStatus claimStatus(String value) {
		return StepValueConverter.claimStatus(value);
	}

	/**
	 * 領収書の有無（あり、なし）を変換する。
	 */
	@ParameterType(name = "領収書", value = "あり|なし")
	public Boolean receiptAttached(String value) {
		return StepValueConverter.receiptAttached(value);
	}

	/**
	 * 受け付けない理由を変換する。
	 */
	@ParameterType(name = "受け付けない理由", value = "金額が下限に満たない|発生日が未来の日付である|申請期限を過ぎている|領収書が添付されていない")
	public RejectionReason rejectionReason(String value) {
		return StepValueConverter.rejectionReason(value);
	}

	/**
	 * 「」で囲んだ文面を変換する。「」の中だけを返す。
	 */
	@ParameterType(name = "文面", value = "「([^」]*)」")
	public String message(String message) {
		return message;
	}

	/**
	 * 経費申請の内容の入力項目を変換する。文字列のまま返す。
	 */
	@ParameterType(name = "入力項目", value = "種別|金額|発生日|摘要|領収書の有無")
	public String inputItem(String name) {
		return name;
	}
}
