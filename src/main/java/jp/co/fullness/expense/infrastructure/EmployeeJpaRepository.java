package jp.co.fullness.expense.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 社員の JPA 用のクラスを扱う Spring Data JPA のインターフェース。
 */
public interface EmployeeJpaRepository extends JpaRepository<EmployeeEntity, String> {
}
