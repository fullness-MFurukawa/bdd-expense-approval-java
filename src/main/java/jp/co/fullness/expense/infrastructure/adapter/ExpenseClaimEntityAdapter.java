package jp.co.fullness.expense.infrastructure.adapter;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.infrastructure.entity.ExpenseClaimEntity;
import jp.co.fullness.expense.shared.adapter.BidirectionalAdapter;

/**
 * 経費申請と、経費申請を保存する JPA 用のクラスを相互に変換する（infrastructure.md「2. JPA 用のクラスと、ドメイン層のクラスの分離」、D-093）。
 *
 * <p>復元は {@link ExpenseClaim#restore} で行い、検証と承認ルートの決定は行わない。
 */
@Component
public class ExpenseClaimEntityAdapter implements BidirectionalAdapter<ExpenseClaim, ExpenseClaimEntity> {

	@Override
	public ExpenseClaimEntity convert(ExpenseClaim source) {
		return new ExpenseClaimEntity(source.id().value(), source.applicantId().value(), source.type(),
				source.amount().value(), source.incurredOn(), source.description(), source.receiptAttached(),
				source.status(), source.approvalRoute().roles(), source.approvedRoles());
	}

	@Override
	public ExpenseClaim restore(ExpenseClaimEntity target) {
		return ExpenseClaim.restore(new ExpenseClaimId(target.getId()), new EmployeeId(target.getApplicantId()),
				target.getType(), new Money(target.getAmount()), target.getIncurredOn(), target.getDescription(),
				target.isReceiptAttached(), target.getStatus(),
				new ApprovalRoute(target.getApprovalRoute()), target.getApprovedRoles());
	}
}
