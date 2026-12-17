package jp.co.fullness.expense.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import jp.co.fullness.expense.infrastructure.entity.EmployeeEntity;

/**
 * 社員の JPA 用のクラスを扱う Spring Data JPA のインターフェイス。
 */
public interface EmployeeJpaRepository extends JpaRepository<EmployeeEntity, String> {
}
