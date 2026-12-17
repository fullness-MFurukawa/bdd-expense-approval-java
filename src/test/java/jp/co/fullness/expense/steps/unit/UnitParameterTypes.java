package jp.co.fullness.expense.steps.unit;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import io.cucumber.java.ParameterType;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;

/**
 * 単体テストのステップ文のパラメータ型。
 *
 * <p>日本語の名称と列挙の値の対応は、対訳表（docs/shared/glossary.md）の「列挙の値」に従う。
 * 既存の steps.common.ParameterTypes と重複するパラメータ型は定義しない。
 */
public class UnitParameterTypes {

	private static final Map<String, ClaimStatus> CLAIM_STATUSES = Map.of(
			"承認待ち", ClaimStatus.PENDING_APPROVAL,
			"差戻し", ClaimStatus.RETURNED,
			"承認済み", ClaimStatus.APPROVED,
			"精算済み", ClaimStatus.SETTLED,
			"取下げ済み", ClaimStatus.WITHDRAWN);

	private static final Map<String, ApproverRole> APPROVER_ROLES = Map.of(
			"上長", ApproverRole.SUPERVISOR,
			"部門長", ApproverRole.DEPARTMENT_HEAD,
			"経理", ApproverRole.ACCOUNTING);

	/**
	 * 経費申請の状態を変換する。
	 */
	@ParameterType(name = "状態", value = "承認待ち|差戻し|承認済み|精算済み|取下げ済み")
	public ClaimStatus claimStatus(String name) {
		return CLAIM_STATUSES.get(name);
	}

	/**
	 * 「なし」、または「上長、部門長」の形の承認の記録を変換する。役割を承認の順序に並べ、読点で区切る。
	 */
	@ParameterType(name = "承認の記録", value = "なし|(?:上長|部門長|経理)(?:、(?:上長|部門長|経理))*")
	public List<ApproverRole> approvedRoles(String names) {
		if ("なし".equals(names)) {
			return List.of();
		}
		return Arrays.stream(names.split("、")).map(APPROVER_ROLES::get).toList();
	}
}
