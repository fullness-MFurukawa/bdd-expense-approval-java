package jp.co.fullness.expense.infrastructure.repository;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.repository.ExpenseClaimRepository;
import jp.co.fullness.expense.infrastructure.entity.ExpenseClaimEntity;

/**
 * 経費申請のリポジトリの実装。
 */
@Repository
public class JpaExpenseClaimRepository implements ExpenseClaimRepository {

	private final ExpenseClaimJpaRepository jpaRepository;

	public JpaExpenseClaimRepository(ExpenseClaimJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public void save(ExpenseClaim claim) {
		jpaRepository.save(ExpenseClaimEntity.from(claim));
	}

	@Override
	public Optional<ExpenseClaim> findById(ExpenseClaimId id) {
		return jpaRepository.findById(id.value()).map(ExpenseClaimEntity::toDomain);
	}
}
