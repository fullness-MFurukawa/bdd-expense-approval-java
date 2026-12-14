package jp.co.fullness.expense.infrastructure.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;

/**
 * 社員を保存する JPA 用のクラス。
 */
@Entity
@Table(name = "employee")
public class EmployeeEntity {

	@Id
	private String id;
	private String supervisorId;
	private String departmentHeadId;
	private boolean accountingStaff;

	protected EmployeeEntity() {
	}

	public static EmployeeEntity from(Employee employee) {
		EmployeeEntity entity = new EmployeeEntity();
		entity.id = employee.id().value();
		entity.supervisorId = valueOf(employee.supervisorId());
		entity.departmentHeadId = valueOf(employee.departmentHeadId());
		entity.accountingStaff = employee.accountingStaff();
		return entity;
	}

	public Employee toDomain() {
		return new Employee(new EmployeeId(id), idOf(supervisorId), idOf(departmentHeadId), accountingStaff);
	}

	private static String valueOf(EmployeeId id) {
		return id == null ? null : id.value();
	}

	private static EmployeeId idOf(String value) {
		return value == null ? null : new EmployeeId(value);
	}
}
