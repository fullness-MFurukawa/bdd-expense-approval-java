package jp.co.fullness.expense.infrastructure;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 経費申請の JPA 用のクラスを扱う Spring Data JPA のインターフェース。
 */
public interface ExpenseClaimJpaRepository extends JpaRepository<ExpenseClaimEntity, UUID> {
}
