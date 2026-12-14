package jp.co.fullness.expense.infrastructure.initializer;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;

/**
 * 起動の際に、サンプルの社員を登録する（D-057、infrastructure.md「4. サンプルの社員」）。
 */
@Component
public class SampleEmployeeLoader implements ApplicationRunner {

	private final EmployeeRepository employeeRepository;

	public SampleEmployeeLoader(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		EmployeeId supervisor = new EmployeeId("E002");
		EmployeeId departmentHead = new EmployeeId("E003");
		employeeRepository.save(new Employee(new EmployeeId("E001"), supervisor, departmentHead, false));
		employeeRepository.save(new Employee(supervisor, null, null, false));
		employeeRepository.save(new Employee(departmentHead, null, null, false));
		employeeRepository.save(new Employee(new EmployeeId("E004"), null, null, true));
	}
}
