package jp.co.fullness.expense.infrastructure.adapter;

import org.springframework.stereotype.Component;

import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.infrastructure.entity.EmployeeEntity;
import jp.co.fullness.expense.shared.adapter.BidirectionalAdapter;

/**
 * 社員と、社員を保存する JPA 用のクラスを相互に変換する（infrastructure.md「2. JPA 用のクラスと、ドメイン層のクラスの分離」、D-093）。
 */
@Component
public class EmployeeEntityAdapter implements BidirectionalAdapter<Employee, EmployeeEntity> {

	@Override
	public EmployeeEntity convert(Employee source) {
		return new EmployeeEntity(source.id().value(), valueOf(source.supervisorId()),
				valueOf(source.departmentHeadId()), source.accountingStaff());
	}

	@Override
	public Employee restore(EmployeeEntity target) {
		return new Employee(new EmployeeId(target.getId()), idOf(target.getSupervisorId()),
				idOf(target.getDepartmentHeadId()), target.isAccountingStaff());
	}

	private static String valueOf(EmployeeId id) {
		return id == null ? null : id.value();
	}

	private static EmployeeId idOf(String value) {
		return value == null ? null : new EmployeeId(value);
	}
}
