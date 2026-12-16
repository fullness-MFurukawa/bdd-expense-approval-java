package jp.co.fullness.expense.infrastructure.repository;

import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.infrastructure.entity.EmployeeEntity;
import jp.co.fullness.expense.shared.exception.InternalException;

/**
 * 社員のリポジトリの実装。
 *
 * <p>データベースへのアクセスの例外（{@link DataAccessException}）は、原因を保持した
 * {@link InternalException} に変換する（D-072）。保存は、制約違反などをこの処理の中で検出するため、
 * 直ちにデータベースに反映する（{@code saveAndFlush}）。
 */
@Repository
public class JpaEmployeeRepository implements EmployeeRepository {

	private final EmployeeJpaRepository jpaRepository;

	public JpaEmployeeRepository(EmployeeJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public void save(Employee employee) {
		try {
			jpaRepository.saveAndFlush(EmployeeEntity.from(employee));
		} catch (DataAccessException e) {
			throw new InternalException("社員の保存に失敗した", e);
		}
	}

	@Override
	public Optional<Employee> findById(EmployeeId id) {
		try {
			return jpaRepository.findById(id.value()).map(EmployeeEntity::toDomain);
		} catch (DataAccessException e) {
			throw new InternalException("社員の取得に失敗した", e);
		}
	}
}
