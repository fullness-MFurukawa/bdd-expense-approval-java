package jp.co.fullness.expense.domain.model;

import java.util.ArrayList;

import jp.co.fullness.expense.domain.factory.DomainFactory;
import jp.co.fullness.expense.domain.factory.Factory;

/**
 * 経費申請の組み立ての元になる値から、経費申請を組み立てる（domain.md「経費申請の識別子と復元」、D-094）。
 *
 * <p>集約を組み立てるだけとし、検証と承認ルートの決定は行わない。保存された状態、承認ルート、承認の記録を、
 * そのまま経費申請に与える。経費申請の復元は、この Factory を通す方法だけとする。
 */
@DomainFactory
public class ExpenseClaimFactoryImpl implements Factory<ExpenseClaimSnapshot, ExpenseClaim> {

	@Override
	public ExpenseClaim create(ExpenseClaimSnapshot source) {
		return new ExpenseClaim(source.id(), source.applicantId(), source.type(), source.amount(),
				source.incurredOn(), source.description(), source.receiptAttached(), source.status(),
				source.approvalRoute(), new ArrayList<>(source.approvedRoles()));
	}
}
