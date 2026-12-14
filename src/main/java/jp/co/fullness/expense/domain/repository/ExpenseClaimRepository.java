package jp.co.fullness.expense.domain.repository;

import java.util.Optional;

import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;

/**
 * 経費申請のリポジトリ。実装はインフラストラクチャ層に置く。
 */
public interface ExpenseClaimRepository {

	/**
	 * 経費申請を保存する。
	 */
	void save(ExpenseClaim claim);

	/**
	 * 識別子で経費申請を取得する。
	 *
	 * @return 経費申請。存在しない場合は空
	 */
	Optional<ExpenseClaim> findById(ExpenseClaimId id);
}
