package jp.co.fullness.expense.presentation.adapter;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.presentation.response.ExpenseClaimResponse;
import jp.co.fullness.expense.presentation.value.ApproverRoleValue;
import jp.co.fullness.expense.presentation.value.ClaimStatusValue;
import jp.co.fullness.expense.presentation.value.ExpenseTypeValue;
import jp.co.fullness.expense.shared.adapter.Adapter;

/**
 * ユースケースの結果を、応答の本文に変換する（presentation.md「1. 構成」、D-096）。
 *
 * <p>種別、状態、役割は、列挙の値の名前から、プレゼンテーション層の列挙に変換する。
 * 次の承認者がいない場合は null とする。
 */
@Component
public class ExpenseClaimResponseAdapter implements Adapter<ExpenseClaimResult, ExpenseClaimResponse> {

	@Override
	public ExpenseClaimResponse convert(ExpenseClaimResult source) {
		return new ExpenseClaimResponse(source.id(), source.applicantId(), ExpenseTypeValue.valueOf(source.type()),
				source.amount(), source.incurredOn(), source.description(), source.receiptAttached(),
				ClaimStatusValue.valueOf(source.status()),
				source.approvalRoute().stream().map(ApproverRoleValue::valueOf).toList(),
				source.nextApprover() == null ? null : ApproverRoleValue.valueOf(source.nextApprover()));
	}
}
