package jp.co.fullness.expense.application.adapter;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.application.result.ExpenseClaimResult;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.shared.adapter.Adapter;

/**
 * 経費申請を、ユースケースの結果に変換する（application.md「1. 構成」、D-095）。
 *
 * <p>種別、状態、役割は、列挙の値の名前に変換する。次の承認者がいない場合は null とする。
 */
@Component
public class ExpenseClaimResultAdapter implements Adapter<ExpenseClaim, ExpenseClaimResult> {

	@Override
	public ExpenseClaimResult convert(ExpenseClaim source) {
		return new ExpenseClaimResult(source.id().value(), source.applicantId().value(), source.type().name(),
				source.amount().value(), source.incurredOn(), source.description(), source.receiptAttached(),
				source.status().name(), source.approvalRoute().roles().stream().map(ApproverRole::name).toList(),
				source.nextApprover().map(ApproverRole::name).orElse(null));
	}
}
