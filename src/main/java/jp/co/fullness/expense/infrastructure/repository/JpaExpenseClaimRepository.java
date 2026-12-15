package jp.co.fullness.expense.infrastructure.repository;

import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import jp.co.fullness.expense.domain.exception.InternalException;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.infrastructure.entity.ExpenseClaimEntity;

/**
 * 経費申請のリポジトリの実装。
 *
 * <p>データベースへのアクセスの例外（{@link DataAccessException}）は、原因を保持した
 * {@link InternalException} に変換する（D-072）。保存は、制約違反などをこの処理の中で検出するため、
 * 直ちにデータベースに反映する（{@code saveAndFlush}）。
 */
@Repository
public class JpaExpenseClaimRepository implements ExpenseClaimRepository {

	private final ExpenseClaimJpaRepository jpaRepository;

	public JpaExpenseClaimRepository(ExpenseClaimJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public void save(ExpenseClaim claim) {
		try {
			jpaRepository.saveAndFlush(ExpenseClaimEntity.from(claim));
		} catch (DataAccessException e) {
			throw new InternalException("経費申請の保存に失敗した", e);
		}
	}

	@Override
	public Optional<ExpenseClaim> findById(ExpenseClaimId id) {
		try {
			return jpaRepository.findById(id.value()).map(ExpenseClaimEntity::toDomain);
		} catch (DataAccessException e) {
			throw new InternalException("経費申請の取得に失敗した", e);
		}
	}
}
