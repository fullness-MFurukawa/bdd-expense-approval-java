package jp.co.fullness.expense.domain.model;

/**
 * 社員。
 *
 * <p>経費精算と同じ領域に置くのは、サンプルとしての簡略化である（D-043）。
 *
 * @param id 社員の識別子
 * @param supervisorId 上長である社員の識別子。上長がいない場合は null
 * @param departmentHeadId 部門長である社員の識別子。部門長がいない場合は null
 * @param accountingStaff 経理部門の担当者であるかどうか
 */
public record Employee(EmployeeId id, EmployeeId supervisorId, EmployeeId departmentHeadId,
		boolean accountingStaff) {
}
