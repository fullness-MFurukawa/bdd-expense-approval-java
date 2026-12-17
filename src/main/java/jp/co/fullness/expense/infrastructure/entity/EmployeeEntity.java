package jp.co.fullness.expense.infrastructure.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 社員を保存する JPA 用のクラス。
 *
 * <p>値の保持だけを担当する。社員との変換は、infrastructure.adapter の EmployeeEntityAdapter が行う（D-093）。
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

	public EmployeeEntity(String id, String supervisorId, String departmentHeadId, boolean accountingStaff) {
		this.id = id;
		this.supervisorId = supervisorId;
		this.departmentHeadId = departmentHeadId;
		this.accountingStaff = accountingStaff;
	}

	public String getId() {
		return id;
	}

	public String getSupervisorId() {
		return supervisorId;
	}

	public String getDepartmentHeadId() {
		return departmentHeadId;
	}

	public boolean isAccountingStaff() {
		return accountingStaff;
	}
}
