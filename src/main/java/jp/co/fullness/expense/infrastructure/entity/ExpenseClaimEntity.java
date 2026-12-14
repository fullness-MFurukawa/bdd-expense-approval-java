package jp.co.fullness.expense.infrastructure.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;

/**
 * 経費申請を保存する JPA 用のクラス。
 */
@Entity
@Table(name = "expense_claim")
public class ExpenseClaimEntity {

	@Id
	private UUID id;
	private String applicantId;
	@Enumerated(EnumType.STRING)
	private ExpenseType type;
	private long amount;
	private LocalDate incurredOn;
	private String description;
	private boolean receiptAttached;
	@Enumerated(EnumType.STRING)
	private ClaimStatus status;

	/** 承認ルート（承認の順序） */
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "expense_claim_approval_route", joinColumns = @JoinColumn(name = "expense_claim_id"))
	@OrderColumn(name = "order_index")
	@Enumerated(EnumType.STRING)
	@Column(name = "role")
	private List<ApproverRole> approvalRoute = new ArrayList<>();

	/** 承認の記録（承認の順序） */
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "expense_claim_approved_role", joinColumns = @JoinColumn(name = "expense_claim_id"))
	@OrderColumn(name = "order_index")
	@Enumerated(EnumType.STRING)
	@Column(name = "role")
	private List<ApproverRole> approvedRoles = new ArrayList<>();

	protected ExpenseClaimEntity() {
	}

	public static ExpenseClaimEntity from(ExpenseClaim claim) {
		ExpenseClaimEntity entity = new ExpenseClaimEntity();
		entity.id = claim.id().value();
		entity.applicantId = claim.applicantId().value();
		entity.type = claim.type();
		entity.amount = claim.amount().value();
		entity.incurredOn = claim.incurredOn();
		entity.description = claim.description();
		entity.receiptAttached = claim.receiptAttached();
		entity.status = claim.status();
		entity.approvalRoute = new ArrayList<>(claim.approvalRoute().roles());
		entity.approvedRoles = new ArrayList<>(claim.approvedRoles());
		return entity;
	}

	/**
	 * 保存された内容から経費申請を復元する。検証と承認ルートの決定は行わない。
	 */
	public ExpenseClaim toDomain() {
		return ExpenseClaim.restore(new ExpenseClaimId(id), new EmployeeId(applicantId), type, new Money(amount),
				incurredOn, description, receiptAttached, status, new ApprovalRoute(List.copyOf(approvalRoute)),
				approvedRoles);
	}
}
