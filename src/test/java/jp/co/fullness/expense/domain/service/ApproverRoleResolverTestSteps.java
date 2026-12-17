package jp.co.fullness.expense.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;

/**
 * ApproverRoleResolver の単体テストのステップ定義（features/domain/service/ApproverRoleResolver.feature）。
 *
 * <p>業務の規則は記述しない。ApproverRoleResolver の呼び出しと、結果の検証だけを行う。
 * 申請者、上長、部門長、経理部門の担当者、それ以外の社員は、それぞれ別の社員とする。
 * 上長と部門長は、経理部門の担当者ではない。
 */
public class ApproverRoleResolverTestSteps {

	/** 申請者 */
	private static final EmployeeId APPLICANT_ID = new EmployeeId("applicant");
	/** 申請者の上長 */
	private static final EmployeeId SUPERVISOR_ID = new EmployeeId("supervisor");
	/** 申請者の部門長 */
	private static final EmployeeId DEPARTMENT_HEAD_ID = new EmployeeId("department-head");
	/** 経理部門の担当者 */
	private static final EmployeeId ACCOUNTING_STAFF_ID = new EmployeeId("accounting-staff");
	/** 申請者の上長、部門長、経理部門の担当者のいずれでもない社員 */
	private static final EmployeeId OTHER_EMPLOYEE_ID = new EmployeeId("other-employee");

	/** 役割の判定 */
	private final ApproverRoleResolver approverRoleResolver = new ApproverRoleResolver();

	/** 申請者が経理部門の担当者であるかどうか */
	private boolean applicantIsAccountingStaff;
	/** 操作する社員。申請者本人の場合は使用せず、判定の時点で申請者とする */
	private Employee operator;
	/** 操作する社員が申請者本人であるかどうか */
	private boolean operatorIsApplicant;
	/** 役割の判定の結果 */
	private Optional<ApproverRole> resolvedRole;

	@前提("申請者には、上長と部門長がいる")
	public void applicantHasSupervisorAndDepartmentHead() {
		applicantIsAccountingStaff = false;
	}

	@前提("申請者は経理部門の担当者である")
	public void applicantIsAccountingStaff() {
		applicantIsAccountingStaff = true;
	}

	@前提("操作する社員は申請者の上長である")
	public void operatorIsSupervisorOfApplicant() {
		operator = new Employee(SUPERVISOR_ID, null, null, false);
	}

	@前提("操作する社員は申請者の部門長である")
	public void operatorIsDepartmentHeadOfApplicant() {
		operator = new Employee(DEPARTMENT_HEAD_ID, null, null, false);
	}

	@前提("操作する社員は経理部門の担当者である")
	public void operatorIsAccountingStaff() {
		operator = new Employee(ACCOUNTING_STAFF_ID, null, null, true);
	}

	@前提("操作する社員は申請者本人である")
	public void operatorIsApplicant() {
		operatorIsApplicant = true;
	}

	@前提("操作する社員は、申請者の上長、部門長、経理部門の担当者のいずれでもない")
	public void operatorIsOtherEmployee() {
		operator = new Employee(OTHER_EMPLOYEE_ID, null, null, false);
	}

	@もし("役割を判定する")
	public void resolvesRole() {
		Employee applicant = new Employee(APPLICANT_ID, SUPERVISOR_ID, DEPARTMENT_HEAD_ID, applicantIsAccountingStaff);
		Employee operatingEmployee = operatorIsApplicant ? applicant : operator;
		resolvedRole = approverRoleResolver.resolve(operatingEmployee, applicant);
	}

	@ならば("役割は{役割}になる")
	public void roleIs(ApproverRole role) {
		assertThat(resolvedRole).isEqualTo(Optional.of(role));
	}

	@ならば("役割なしになる")
	public void roleIsNone() {
		assertThat(resolvedRole).isEmpty();
	}
}
