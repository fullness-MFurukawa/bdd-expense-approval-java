package jp.co.fullness.expense.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jp.co.fullness.expense.domain.exception.ClaimRejectedException;
import jp.co.fullness.expense.domain.exception.OperationNotAllowedException;
import jp.co.fullness.expense.domain.service.ApprovalRoutePolicy;
import jp.co.fullness.expense.domain.service.SubmissionPolicy;

/**
 * 経費申請。申請の内容、状態、承認ルート、承認の記録を保持する集約ルート。
 */
public class ExpenseClaim {

	/** 経費申請の識別子 */
	private final ExpenseClaimId id;
	/** 申請者 */
	private EmployeeId applicantId;
	/** 種別 */
	private ExpenseType type;
	/** 金額 */
	private Money amount;
	/** 発生日 */
	private LocalDate incurredOn;
	/** 摘要 */
	private String description;
	/** 領収書の有無 */
	private boolean receiptAttached;
	/** 状態 */
	private ClaimStatus status;
	/** 承認ルート */
	private ApprovalRoute approvalRoute;
	/** 承認の記録（承認した役割を、承認の順序で保持する） */
	private List<ApproverRole> approvedRoles;

	private ExpenseClaim(ExpenseClaimId id, EmployeeId applicantId, ExpenseType type, Money amount,
			LocalDate incurredOn, String description, boolean receiptAttached, ClaimStatus status,
			ApprovalRoute approvalRoute, List<ApproverRole> approvedRoles) {
		this.id = id;
		this.applicantId = applicantId;
		this.type = type;
		this.amount = amount;
		this.incurredOn = incurredOn;
		this.description = description;
		this.receiptAttached = receiptAttached;
		this.status = status;
		this.approvalRoute = approvalRoute;
		this.approvedRoles = approvedRoles;
	}

	/**
	 * 申請する（REQ-1）。経費申請の識別子は、この処理の中で生成する。
	 *
	 * @param submissionPolicy 申請の検証
	 * @param approvalRoutePolicy 承認ルートの決定
	 * @return 承認待ちの経費申請
	 * @throws ClaimRejectedException 申請の内容が検証で受け付けられない場合（REQ-1-E1 から REQ-1-E4）
	 */
	public static ExpenseClaim submit(EmployeeId applicantId, ExpenseType type, Money amount,
			LocalDate incurredOn, String description, boolean receiptAttached, LocalDate submittedOn,
			SubmissionPolicy submissionPolicy, ApprovalRoutePolicy approvalRoutePolicy) {
		submissionPolicy.validate(amount, incurredOn, receiptAttached, submittedOn);
		ApprovalRoute approvalRoute = approvalRoutePolicy.decide(type, amount);
		return new ExpenseClaim(ExpenseClaimId.generate(), applicantId, type, amount, incurredOn, description,
				receiptAttached, ClaimStatus.PENDING_APPROVAL, approvalRoute, new ArrayList<>());
	}

	/**
	 * 保存された内容から経費申請を復元する。検証と承認ルートの決定は行わない。
	 *
	 * <p>インフラストラクチャ層の Adapter と、ドメイン層の単体テスト（前提の経費申請の作成）から使用する。
	 *
	 * @return 復元した経費申請
	 */
	public static ExpenseClaim restore(ExpenseClaimId id, EmployeeId applicantId, ExpenseType type, Money amount,
			LocalDate incurredOn, String description, boolean receiptAttached, ClaimStatus status,
			ApprovalRoute approvalRoute, List<ApproverRole> approvedRoles) {
		return new ExpenseClaim(id, applicantId, type, amount, incurredOn, description, receiptAttached, status,
				approvalRoute, new ArrayList<>(approvedRoles));
	}

	/**
	 * 承認する（REQ-2）。
	 *
	 * @param approverRole 操作する承認者の役割
	 * @throws OperationNotAllowedException 承認待ちの状態でない場合（REQ-2-E2）、
	 *         または操作する承認者が次の承認者でない場合（REQ-2-E1）
	 */
	public void approve(ApproverRole approverRole) {
		if (status != ClaimStatus.PENDING_APPROVAL) {
			throw new OperationNotAllowedException();
		}
		if (!nextApprover().equals(Optional.of(approverRole))) {
			throw new OperationNotAllowedException();
		}
		approvedRoles.add(approverRole);
		if (nextApprover().isEmpty()) {
			status = ClaimStatus.APPROVED;
		}
	}

	/**
	 * 差し戻す（REQ-3）。
	 *
	 * @param approverRole 操作する承認者の役割
	 * @throws OperationNotAllowedException 承認待ちの状態でない場合（REQ-3-E2）、
	 *         または操作する承認者が次の承認者でない場合（REQ-3-E1）
	 */
	public void sendBack(ApproverRole approverRole) {
		if (status != ClaimStatus.PENDING_APPROVAL) {
			throw new OperationNotAllowedException();
		}
		if (!nextApprover().equals(Optional.of(approverRole))) {
			throw new OperationNotAllowedException();
		}
		status = ClaimStatus.RETURNED;
	}

	/**
	 * 修正して再申請する（REQ-4）。
	 *
	 * <p>修正後の内容を検証し、修正後の金額と種別から承認ルートを決定し直す。
	 * それまでの承認を取り消し、承認待ちの状態にする。
	 *
	 * @param operatorId 操作する社員
	 * @param resubmittedOn 再申請の日。申請期限と未来の日付の判定の基準とする
	 * @param submissionPolicy 申請の検証
	 * @param approvalRoutePolicy 承認ルートの決定
	 * @throws OperationNotAllowedException 差戻しの状態でない場合（REQ-4-E1）、
	 *         または操作する社員が申請者でない場合（REQ-4-E2）
	 * @throws ClaimRejectedException 修正後の内容が検証で受け付けられない場合（REQ-4-E3）
	 */
	public void resubmit(EmployeeId operatorId, ExpenseType type, Money amount, LocalDate incurredOn,
			String description, boolean receiptAttached, LocalDate resubmittedOn,
			SubmissionPolicy submissionPolicy, ApprovalRoutePolicy approvalRoutePolicy) {
		if (status != ClaimStatus.RETURNED) {
			throw new OperationNotAllowedException();
		}
		if (!applicantId.equals(operatorId)) {
			throw new OperationNotAllowedException();
		}
		submissionPolicy.validate(amount, incurredOn, receiptAttached, resubmittedOn);
		this.type = type;
		this.amount = amount;
		this.incurredOn = incurredOn;
		this.description = description;
		this.receiptAttached = receiptAttached;
		this.approvalRoute = approvalRoutePolicy.decide(type, amount);
		this.approvedRoles.clear();
		this.status = ClaimStatus.PENDING_APPROVAL;
	}

	/**
	 * 取り下げる（REQ-6）。
	 *
	 * @param operatorId 操作する社員
	 * @throws OperationNotAllowedException 承認待ちまたは差戻しの状態でない場合（REQ-6-E1）、
	 *         または操作する社員が申請者でない場合（REQ-6-E2）
	 */
	public void withdraw(EmployeeId operatorId) {
		if (status != ClaimStatus.PENDING_APPROVAL && status != ClaimStatus.RETURNED) {
			throw new OperationNotAllowedException();
		}
		if (!applicantId.equals(operatorId)) {
			throw new OperationNotAllowedException();
		}
		status = ClaimStatus.WITHDRAWN;
	}

	/**
	 * 精算する（REQ-7）。
	 *
	 * @param approverRole 操作する承認者の役割
	 * @throws OperationNotAllowedException 承認済みの状態でない場合（REQ-7-E1）、
	 *         または操作する承認者の役割が経理でない場合（REQ-7-E2）
	 */
	public void settle(ApproverRole approverRole) {
		if (status != ClaimStatus.APPROVED) {
			throw new OperationNotAllowedException();
		}
		if (approverRole != ApproverRole.ACCOUNTING) {
			throw new OperationNotAllowedException();
		}
		status = ClaimStatus.SETTLED;
	}

	/**
	 * 次の承認者（REQ-2、REQ-5）。
	 *
	 * @return 次の承認者の役割。次の承認者がいない場合は空
	 */
	public Optional<ApproverRole> nextApprover() {
		return approvalRoute.nextApprover(approvedRoles);
	}

	public ExpenseClaimId id() {
		return id;
	}

	public EmployeeId applicantId() {
		return applicantId;
	}

	public ExpenseType type() {
		return type;
	}

	public Money amount() {
		return amount;
	}

	public LocalDate incurredOn() {
		return incurredOn;
	}

	public String description() {
		return description;
	}

	public boolean receiptAttached() {
		return receiptAttached;
	}

	public ClaimStatus status() {
		return status;
	}

	public ApprovalRoute approvalRoute() {
		return approvalRoute;
	}

	public List<ApproverRole> approvedRoles() {
		return List.copyOf(approvedRoles);
	}
}
