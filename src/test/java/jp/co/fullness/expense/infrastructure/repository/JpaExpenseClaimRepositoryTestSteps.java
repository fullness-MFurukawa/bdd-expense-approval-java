package jp.co.fullness.expense.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.steps.common.ParameterTypes;
import jp.co.fullness.expense.steps.unit.UnitParameterTypes;

/**
 * JpaExpenseClaimRepository の結合テストのステップ定義
 * （features/infrastructure/repository/JpaExpenseClaimRepository.feature）。
 *
 * <p>業務の規則は記述しない。リポジトリの実装の呼び出しと、結果の照合だけを行う。
 * 表の値の変換は、既存のパラメータ型のメソッドを呼び出して行う。
 */
public class JpaExpenseClaimRepositoryTestSteps {

	/** 「2027年9月15日」の形の日付 */
	private static final Pattern DATE = Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日");
	/** 「10,000円」の形の金額 */
	private static final Pattern MONEY = Pattern.compile("(-?[\\d,]+)円");

	private final ParameterTypes parameterTypes = new ParameterTypes();
	private final UnitParameterTypes unitParameterTypes = new UnitParameterTypes();

	/** テストの対象 */
	private final JpaExpenseClaimRepository repository;

	/** 最初に保存した経費申請 */
	private ExpenseClaim firstSaved;
	/** 最後に保存した経費申請（変更後の経費申請を含む） */
	private ExpenseClaim lastSaved;
	/** 取得した経費申請 */
	private Optional<ExpenseClaim> retrieved;

	public JpaExpenseClaimRepositoryTestSteps(JpaExpenseClaimRepository repository) {
		this.repository = repository;
	}

	@前提("次の経費申請を保存した")
	public void claimWasSaved(Map<String, String> items) {
		save(newClaim(items));
	}

	@もし("次の経費申請を保存する")
	public void savesClaim(Map<String, String> items) {
		save(newClaim(items));
	}

	@もし("保存した経費申請を、次の内容に変更して保存する")
	public void savesChangedClaim(Map<String, String> changes) {
		save(change(lastSaved, changes));
	}

	@もし("保存した経費申請の識別子で、経費申請を取得する")
	public void findsSavedClaim() {
		retrieved = repository.findById(lastSaved.id());
	}

	@もし("最初に保存した経費申請の識別子で、経費申請を取得する")
	public void findsFirstSavedClaim() {
		retrieved = repository.findById(firstSaved.id());
	}

	@もし("保存していない識別子で、経費申請を取得する")
	public void findsUnsavedClaim() {
		retrieved = repository.findById(ExpenseClaimId.generate());
	}

	@ならば("取得した経費申請は、保存した経費申請と同じ内容である")
	public void retrievedClaimIsSameAsSaved() {
		assertSameContent(lastSaved);
	}

	@ならば("取得した経費申請は、変更後の経費申請と同じ内容である")
	public void retrievedClaimIsSameAsChanged() {
		assertSameContent(lastSaved);
	}

	@ならば("取得した経費申請は、最初に保存した経費申請と同じ内容である")
	public void retrievedClaimIsSameAsFirstSaved() {
		assertSameContent(firstSaved);
	}

	@ならば("経費申請は取得できない")
	public void claimIsNotFound() {
		assertThat(retrieved).isEmpty();
	}

	private void save(ExpenseClaim claim) {
		repository.save(claim);
		if (firstSaved == null) {
			firstSaved = claim;
		}
		lastSaved = claim;
	}

	/**
	 * 経費申請のすべての項目を、承認ルートと承認の記録の順序を含めて照合する。
	 */
	private void assertSameContent(ExpenseClaim expected) {
		assertThat(retrieved).isPresent();
		ExpenseClaim actual = retrieved.get();
		assertThat(actual.id()).isEqualTo(expected.id());
		assertThat(actual.applicantId()).isEqualTo(expected.applicantId());
		assertThat(actual.type()).isEqualTo(expected.type());
		assertThat(actual.amount()).isEqualTo(expected.amount());
		assertThat(actual.incurredOn()).isEqualTo(expected.incurredOn());
		assertThat(actual.description()).isEqualTo(expected.description());
		assertThat(actual.receiptAttached()).isEqualTo(expected.receiptAttached());
		assertThat(actual.status()).isEqualTo(expected.status());
		assertThat(actual.approvalRoute().roles()).containsExactlyElementsOf(expected.approvalRoute().roles());
		assertThat(actual.approvedRoles()).containsExactlyElementsOf(expected.approvedRoles());
	}

	/**
	 * 表のすべての項目から、新しい識別子の経費申請を作る。
	 */
	private ExpenseClaim newClaim(Map<String, String> items) {
		return ExpenseClaim.restore(ExpenseClaimId.generate(),
				new EmployeeId(items.get("申請者")),
				expenseType(items.get("種別")),
				money(items.get("金額")),
				date(items.get("発生日")),
				items.get("摘要"),
				parameterTypes.receiptAttached(items.get("領収書の有無")),
				claimStatus(items.get("状態")),
				parameterTypes.approvalRoute(items.get("承認ルート")),
				unitParameterTypes.approvedRoles(items.get("承認の記録")));
	}

	/**
	 * 同じ識別子で、表に書いた項目だけを変更した経費申請を作る。表に書かない項目は、変更前の値のままとする。
	 */
	private ExpenseClaim change(ExpenseClaim before, Map<String, String> changes) {
		Map<String, String> items = new HashMap<>(changes);
		ExpenseType type = items.containsKey("種別") ? expenseType(items.get("種別")) : before.type();
		Money amount = items.containsKey("金額") ? money(items.get("金額")) : before.amount();
		LocalDate incurredOn = items.containsKey("発生日") ? date(items.get("発生日")) : before.incurredOn();
		String description = items.getOrDefault("摘要", before.description());
		boolean receiptAttached = items.containsKey("領収書の有無")
				? parameterTypes.receiptAttached(items.get("領収書の有無"))
				: before.receiptAttached();
		ClaimStatus status = items.containsKey("状態") ? claimStatus(items.get("状態")) : before.status();
		ApprovalRoute approvalRoute = items.containsKey("承認ルート")
				? parameterTypes.approvalRoute(items.get("承認ルート"))
				: before.approvalRoute();
		List<ApproverRole> approvedRoles = items.containsKey("承認の記録")
				? unitParameterTypes.approvedRoles(items.get("承認の記録"))
				: before.approvedRoles();
		return ExpenseClaim.restore(before.id(), before.applicantId(), type, amount, incurredOn, description,
				receiptAttached, status, approvalRoute, approvedRoles);
	}

	private ExpenseType expenseType(String value) {
		return require(parameterTypes.expenseType(value), "種別", value);
	}

	private ClaimStatus claimStatus(String value) {
		return require(unitParameterTypes.claimStatus(value), "状態", value);
	}

	private Money money(String value) {
		Matcher m = matchOrFail(MONEY, value, "金額");
		return parameterTypes.money(m.group(1));
	}

	private LocalDate date(String value) {
		Matcher m = matchOrFail(DATE, value, "発生日");
		return parameterTypes.date(m.group(1), m.group(2), m.group(3));
	}

	private static Matcher matchOrFail(Pattern pattern, String value, String item) {
		Matcher m = pattern.matcher(value);
		if (!m.matches()) {
			throw new IllegalArgumentException(item + "の形式が正しくない: " + value);
		}
		return m;
	}

	private static <T> T require(T value, String item, String text) {
		if (value == null) {
			throw new IllegalArgumentException(item + "の値が正しくない: " + text);
		}
		return value;
	}
}
