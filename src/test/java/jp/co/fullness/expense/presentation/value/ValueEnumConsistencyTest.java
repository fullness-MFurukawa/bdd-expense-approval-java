package jp.co.fullness.expense.presentation.value;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.ExpenseType;

/**
 * プレゼンテーション層の列挙の値が、ドメイン層の列挙の値と、名前と順序ともに一致することを検証する（D-096）。
 *
 * <p>プレゼンテーション層とアプリケーション層の Adapter は、列挙の値の名前で変換するため、値の名前と順序を一致させる。
 */
class ValueEnumConsistencyTest {

	@Test
	void expenseTypeValueMatchesExpenseType() {
		assertThat(names(ExpenseTypeValue.values())).containsExactlyElementsOf(names(ExpenseType.values()));
	}

	@Test
	void claimStatusValueMatchesClaimStatus() {
		assertThat(names(ClaimStatusValue.values())).containsExactlyElementsOf(names(ClaimStatus.values()));
	}

	@Test
	void approverRoleValueMatchesApproverRole() {
		assertThat(names(ApproverRoleValue.values())).containsExactlyElementsOf(names(ApproverRole.values()));
	}

	private static List<String> names(Enum<?>[] values) {
		return Arrays.stream(values).map(Enum::name).toList();
	}
}
