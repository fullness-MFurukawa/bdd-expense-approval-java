package jp.co.fullness.expense.presentation.adapter;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.application.command.ClaimContent;
import jp.co.fullness.expense.presentation.request.ClaimContentRequest;
import jp.co.fullness.expense.shared.adapter.Adapter;

/**
 * 要求の本文を、Command の経費申請の内容に変換する（presentation.md「1. 構成」、D-096）。
 *
 * <p>種別は、列挙の値の名前に変換する。
 */
@Component
public class ClaimContentRequestAdapter implements Adapter<ClaimContentRequest, ClaimContent> {

	@Override
	public ClaimContent convert(ClaimContentRequest source) {
		return new ClaimContent(source.type().name(), source.amount(), source.incurredOn(), source.description(),
				source.receiptAttached());
	}
}
