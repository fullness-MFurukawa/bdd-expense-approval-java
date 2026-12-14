package jp.co.fullness.expense.application.interactor;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;

/**
 * 操作する社員を取得する、インタラクターの共通の部品（application.md「登録されていない社員」、D-070）。
 */
@Component
class OperatorFinder {

	private final EmployeeRepository employeeRepository;

	OperatorFinder(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	/**
	 * 操作する社員を取得する。登録されていない場合は、操作を受け付けない（D-050）。
	 *
	 * @throws OperationNotAllowedException 操作する社員が登録されていない場合
	 */
	Employee find(EmployeeId id) {
		return employeeRepository.findById(id).orElseThrow(OperationNotAllowedException::new);
	}
}
