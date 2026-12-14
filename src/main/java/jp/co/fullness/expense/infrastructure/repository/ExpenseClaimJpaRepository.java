package jp.co.fullness.expense.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.fullness.expense.infrastructure.entity.ExpenseClaimEntity;

/**
 * 経費申請の JPA 用のクラスを扱う Spring Data JPA のインターフェース。
 */
public interface ExpenseClaimJpaRepository extends JpaRepository<ExpenseClaimEntity, UUID> {
}
