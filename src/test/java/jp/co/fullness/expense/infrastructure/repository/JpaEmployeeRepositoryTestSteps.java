package jp.co.fullness.expense.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;

/**
 * JpaEmployeeRepository の結合テストのステップ定義
 * （features/infrastructure/repository/JpaEmployeeRepository.feature）。
 *
 * <p>業務の規則は記述しない。リポジトリの実装の呼び出しと、結果の照合だけを行う。
 * 表の上長と部門長の「なし」は、上長または部門長がいないこと（null）を表す。
 */
public class JpaEmployeeRepositoryTestSteps {

	/** 上長または部門長がいないことを表す表の値 */
	private static final String NONE = "なし";

	/** テストの対象 */
	private final JpaEmployeeRepository repository;

	/** 最初に保存した社員 */
	private Employee firstSaved;
	/** 最後に保存した社員（変更後の社員を含む） */
	private Employee lastSaved;
	/** 取得した社員 */
	private Optional<Employee> retrieved;

	public JpaEmployeeRepositoryTestSteps(JpaEmployeeRepository repository) {
		this.repository = repository;
	}

	@前提("次の社員を保存した")
	public void employeeWasSaved(Map<String, String> items) {
		save(newEmployee(items));
	}

	@もし("次の社員を保存する")
	public void savesEmployee(Map<String, String> items) {
		save(newEmployee(items));
	}

	@もし("保存した社員を、次の内容に変更して保存する")
	public void savesChangedEmployee(Map<String, String> changes) {
		save(change(lastSaved, changes));
	}

	@もし("保存した社員の識別子で、社員を取得する")
	public void findsSavedEmployee() {
		retrieved = repository.findById(lastSaved.id());
	}

	@もし("最初に保存した社員の識別子で、社員を取得する")
	public void findsFirstSavedEmployee() {
		retrieved = repository.findById(firstSaved.id());
	}

	@もし("保存していない識別子で、社員を取得する")
	public void findsUnsavedEmployee() {
		retrieved = repository.findById(new EmployeeId(UUID.randomUUID().toString()));
	}

	@ならば("取得した社員は、保存した社員と同じ内容である")
	public void retrievedEmployeeIsSameAsSaved() {
		assertSameContent(lastSaved);
	}

	@ならば("取得した社員は、変更後の社員と同じ内容である")
	public void retrievedEmployeeIsSameAsChanged() {
		assertSameContent(lastSaved);
	}

	@ならば("取得した社員は、最初に保存した社員と同じ内容である")
	public void retrievedEmployeeIsSameAsFirstSaved() {
		assertSameContent(firstSaved);
	}

	@ならば("社員は取得できない")
	public void employeeIsNotFound() {
		assertThat(retrieved).isEmpty();
	}

	private void save(Employee employee) {
		repository.save(employee);
		if (firstSaved == null) {
			firstSaved = employee;
		}
		lastSaved = employee;
	}

	/**
	 * 社員のすべての項目（社員の識別子、上長、部門長、経理部門の担当者であるかどうか）を照合する。
	 */
	private void assertSameContent(Employee expected) {
		assertThat(retrieved).contains(expected);
	}

	/**
	 * 表のすべての項目から、社員を作る。
	 */
	private static Employee newEmployee(Map<String, String> items) {
		return new Employee(new EmployeeId(items.get("社員の識別子")), employeeIdOrNone(items.get("上長")),
				employeeIdOrNone(items.get("部門長")), accountingStaff(items.get("経理部門の担当者")));
	}

	/**
	 * 同じ識別子で、表に書いた項目だけを変更した社員を作る。表に書かない項目は、変更前の値のままとする。
	 */
	private static Employee change(Employee before, Map<String, String> changes) {
		EmployeeId supervisorId = changes.containsKey("上長")
				? employeeIdOrNone(changes.get("上長"))
				: before.supervisorId();
		EmployeeId departmentHeadId = changes.containsKey("部門長")
				? employeeIdOrNone(changes.get("部門長"))
				: before.departmentHeadId();
		boolean accountingStaff = changes.containsKey("経理部門の担当者")
				? accountingStaff(changes.get("経理部門の担当者"))
				: before.accountingStaff();
		return new Employee(before.id(), supervisorId, departmentHeadId, accountingStaff);
	}

	private static EmployeeId employeeIdOrNone(String value) {
		return NONE.equals(value) ? null : new EmployeeId(value);
	}

	private static boolean accountingStaff(String value) {
		return switch (value) {
			case "はい" -> true;
			case "いいえ" -> false;
			default -> throw new IllegalArgumentException("経理部門の担当者の値が正しくない: " + value);
		};
	}
}
