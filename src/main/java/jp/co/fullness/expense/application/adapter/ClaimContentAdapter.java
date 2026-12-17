package jp.co.fullness.expense.application.adapter;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.application.command.ClaimContent;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.shared.adapter.Adapter;

/**
 * Command の経費申請の内容を、ドメイン層の値に変換する（application.md「1. 構成」、D-095）。
 */
@Component
public class ClaimContentAdapter implements Adapter<ClaimContent, ClaimContentValues> {

	@Override
	public ClaimContentValues convert(ClaimContent source) {
		return new ClaimContentValues(ExpenseType.valueOf(source.type()), new Money(source.amount()),
				source.incurredOn(), source.description(), source.receiptAttached());
	}
}
