package jp.co.fullness.expense.infrastructure;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;

/**
 * 社員のリポジトリの実装。
 */
@Repository
public class JpaEmployeeRepository implements EmployeeRepository {

	private final EmployeeJpaRepository jpaRepository;

	public JpaEmployeeRepository(EmployeeJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public void save(Employee employee) {
		jpaRepository.save(EmployeeEntity.from(employee));
	}

	@Override
	public Optional<Employee> findById(EmployeeId id) {
		return jpaRepository.findById(id.value()).map(EmployeeEntity::toDomain);
	}
}
