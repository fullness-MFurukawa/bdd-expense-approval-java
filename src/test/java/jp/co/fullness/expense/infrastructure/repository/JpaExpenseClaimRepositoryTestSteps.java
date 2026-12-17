package jp.co.fullness.expense.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.factory.Factory;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseClaimSnapshot;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.steps.common.StepValueConverter;

/**
 * JpaExpenseClaimRepository の結合テストのステップ定義
 * （features/infrastructure/repository/JpaExpenseClaimRepository.feature）。
 *
 * <p>業務の規則は記述しない。リポジトリの実装の呼び出しと、結果の照合だけを行う。
 * 表の値の変換は、StepValueConverter を呼び出して行う。
 * 保存する経費申請と、照合に使用する経費申請は、どちらも Factory で作成する（D-094）。
 */
public class JpaExpenseClaimRepositoryTestSteps {

	/** テストの対象 */
	private final JpaExpenseClaimRepository repository;
	/** 保存する経費申請と、照合に使用する経費申請を組み立てる Factory */
	private final Factory<ExpenseClaimSnapshot, ExpenseClaim> factory;

	/** 最初に保存した経費申請 */
	private ExpenseClaim firstSaved;
	/** 最後に保存した経費申請（変更後の経費申請を含む） */
	private ExpenseClaim lastSaved;
	/** 取得した経費申請 */
	private Optional<ExpenseClaim> retrieved;

	public JpaExpenseClaimRepositoryTestSteps(JpaExpenseClaimRepository repository,
			Factory<ExpenseClaimSnapshot, ExpenseClaim> factory) {
		this.repository = repository;
		this.factory = factory;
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
		return factory.create(new ExpenseClaimSnapshot(ExpenseClaimId.generate(),
				new EmployeeId(items.get("申請者")),
				StepValueConverter.expenseType(items.get("種別")),
				StepValueConverter.money(items.get("金額")),
				StepValueConverter.date(items.get("発生日")),
				items.get("摘要"),
				StepValueConverter.receiptAttached(items.get("領収書の有無")),
				StepValueConverter.claimStatus(items.get("状態")),
				StepValueConverter.approvalRoute(items.get("承認ルート")),
				StepValueConverter.approvedRoles(items.get("承認の記録"))));
	}

	/**
	 * 同じ識別子で、表に書いた項目だけを変更した経費申請を作る。表に書かない項目は、変更前の値のままとする。
	 */
	private ExpenseClaim change(ExpenseClaim before, Map<String, String> changes) {
		Map<String, String> items = new HashMap<>(changes);
		ExpenseType type = items.containsKey("種別")
				? StepValueConverter.expenseType(items.get("種別"))
				: before.type();
		Money amount = items.containsKey("金額")
				? StepValueConverter.money(items.get("金額"))
				: before.amount();
		LocalDate incurredOn = items.containsKey("発生日")
				? StepValueConverter.date(items.get("発生日"))
				: before.incurredOn();
		String description = items.getOrDefault("摘要", before.description());
		boolean receiptAttached = items.containsKey("領収書の有無")
				? StepValueConverter.receiptAttached(items.get("領収書の有無"))
				: before.receiptAttached();
		ClaimStatus status = items.containsKey("状態")
				? StepValueConverter.claimStatus(items.get("状態"))
				: before.status();
		ApprovalRoute approvalRoute = items.containsKey("承認ルート")
				? StepValueConverter.approvalRoute(items.get("承認ルート"))
				: before.approvalRoute();
		List<ApproverRole> approvedRoles = items.containsKey("承認の記録")
				? StepValueConverter.approvedRoles(items.get("承認の記録"))
				: before.approvedRoles();
		return factory.create(new ExpenseClaimSnapshot(before.id(), before.applicantId(), type, amount, incurredOn,
				description, receiptAttached, status, approvalRoute, approvedRoles));
	}
}
