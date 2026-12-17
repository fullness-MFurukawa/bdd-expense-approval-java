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
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.ExpenseType;

/**
 * 経費申請を保存する JPA 用のクラス。
 *
 * <p>値の保持だけを担当する。経費申請との変換は、infrastructure.adapter の ExpenseClaimEntityAdapter が行う（D-093）。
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

	public ExpenseClaimEntity(UUID id, String applicantId, ExpenseType type, long amount, LocalDate incurredOn,
			String description, boolean receiptAttached, ClaimStatus status, List<ApproverRole> approvalRoute,
			List<ApproverRole> approvedRoles) {
		this.id = id;
		this.applicantId = applicantId;
		this.type = type;
		this.amount = amount;
		this.incurredOn = incurredOn;
		this.description = description;
		this.receiptAttached = receiptAttached;
		this.status = status;
		this.approvalRoute = new ArrayList<>(approvalRoute);
		this.approvedRoles = new ArrayList<>(approvedRoles);
	}

	public UUID getId() {
		return id;
	}

	public String getApplicantId() {
		return applicantId;
	}

	public ExpenseType getType() {
		return type;
	}

	public long getAmount() {
		return amount;
	}

	public LocalDate getIncurredOn() {
		return incurredOn;
	}

	public String getDescription() {
		return description;
	}

	public boolean isReceiptAttached() {
		return receiptAttached;
	}

	public ClaimStatus getStatus() {
		return status;
	}

	public List<ApproverRole> getApprovalRoute() {
		return List.copyOf(approvalRoute);
	}

	public List<ApproverRole> getApprovedRoles() {
		return List.copyOf(approvedRoles);
	}
}
