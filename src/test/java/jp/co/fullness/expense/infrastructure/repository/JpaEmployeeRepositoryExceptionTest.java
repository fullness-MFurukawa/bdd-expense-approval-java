package jp.co.fullness.expense.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.infrastructure.adapter.EmployeeEntityAdapter;
import jp.co.fullness.expense.shared.exception.InternalException;

/**
 * 社員のリポジトリの実装が、データベースへのアクセスの例外を InternalException に変換することを検証する（D-072）。
 */
class JpaEmployeeRepositoryExceptionTest {

	private final EmployeeJpaRepository jpaRepository = mock(EmployeeJpaRepository.class);
	private final JpaEmployeeRepository repository = new JpaEmployeeRepository(jpaRepository,
			new EmployeeEntityAdapter());

	@Test
	void saveConvertsDataAccessExceptionToInternalException() {
		var cause = new DataIntegrityViolationException("insert into employee ...");
		when(jpaRepository.saveAndFlush(any())).thenThrow(cause);

		assertThatThrownBy(() -> repository.save(new Employee(new EmployeeId("E001"), null, null, false)))
				.isInstanceOf(InternalException.class)
				.hasCause(cause);
	}

	@Test
	void findByIdConvertsDataAccessExceptionToInternalException() {
		var cause = new DataAccessResourceFailureException("select from employee ...");
		when(jpaRepository.findById(any())).thenThrow(cause);

		assertThatThrownBy(() -> repository.findById(new EmployeeId("E001")))
				.isInstanceOf(InternalException.class)
				.hasCause(cause);
	}
}
