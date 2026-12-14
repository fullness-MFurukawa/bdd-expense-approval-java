package jp.co.fullness.expense.domain.repository;

import java.util.Optional;

import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;

/**
 * 社員のリポジトリ。実装はインフラストラクチャ層に置く。
 */
public interface EmployeeRepository {

	/**
	 * 社員を保存する。サンプルの社員と、テストの社員の登録に使用する。
	 */
	void save(Employee employee);

	/**
	 * 識別子で社員を取得する。
	 *
	 * @return 社員。存在しない場合は空
	 */
	Optional<Employee> findById(EmployeeId id);
}
