package jp.co.fullness.expense.steps.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.domain.model.ApprovalRoute;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.ClaimStatus;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.model.RejectionReason;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.infrastructure.ExpenseClaimJpaRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * 経費申請のステップ定義（申請 API）。
 *
 * <p>業務の規則は記述しない。申請 API の呼び出しと、結果の検証だけを行う。メソッド名は、ドメイン層に対する
 * ステップ定義と同じとする（D-052）。
 */
public class ExpenseClaimApiSteps {

	private static final String BASE_PATH = "/api/expense-claims";
	private static final String EMPLOYEE_ID_HEADER = "X-Employee-Id";

	/** 申請者 */
	private static final EmployeeId APPLICANT_ID = new EmployeeId("applicant");
	/** 申請者の上長 */
	private static final EmployeeId SUPERVISOR_ID = new EmployeeId("supervisor");
	/** 申請者の部門長 */
	private static final EmployeeId DEPARTMENT_HEAD_ID = new EmployeeId("department-head");
	/** 経理部門の担当者 */
	private static final EmployeeId ACCOUNTING_ID = new EmployeeId("accounting");
	/** 申請者でない社員 */
	private static final EmployeeId OTHER_EMPLOYEE_ID = new EmployeeId("other-employee");

	/** シナリオに記述のない金額に与える値 */
	private static final Money DEFAULT_AMOUNT = new Money(1_000);
	/** シナリオに記述のない種別に与える値 */
	private static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;
	/** シナリオに記述のない摘要に与える値 */
	private static final String DEFAULT_DESCRIPTION = "業務のための経費";
	/** シナリオに記述のない領収書の有無に与える値 */
	private static final boolean DEFAULT_RECEIPT_ATTACHED = true;

	private final RestClient restClient;
	private final JsonMapper jsonMapper;
	private final TestClock clock;
	private final EmployeeRepository employeeRepository;
	private final ExpenseClaimJpaRepository expenseClaimJpaRepository;

	/** 今日の日付 */
	private LocalDate today;
	/** 経費申請の識別子 */
	private String claimId;
	/** 最後の応答の状態コード */
	private int lastStatus;
	/** 最後の応答の本文 */
	private JsonNode lastBody;

	public ExpenseClaimApiSteps(@Value("${local.server.port}") int port, JsonMapper jsonMapper, TestClock clock,
			EmployeeRepository employeeRepository, ExpenseClaimJpaRepository expenseClaimJpaRepository) {
		this.restClient = RestClient.builder()
				.baseUrl("http://localhost:" + port)
				.defaultStatusHandler(status -> true, (request, response) -> {
					// 4xx と 5xx も、応答として受け取る
				})
				.build();
		this.jsonMapper = jsonMapper;
		this.clock = clock;
		this.employeeRepository = employeeRepository;
		this.expenseClaimJpaRepository = expenseClaimJpaRepository;
	}

	/**
	 * シナリオの社員を登録し、保存された経費申請を削除する（D-052）。
	 */
	@Before
	public void prepare() {
		employeeRepository.save(new Employee(APPLICANT_ID, SUPERVISOR_ID, DEPARTMENT_HEAD_ID, false));
		employeeRepository.save(new Employee(SUPERVISOR_ID, null, null, false));
		employeeRepository.save(new Employee(DEPARTMENT_HEAD_ID, null, null, false));
		employeeRepository.save(new Employee(ACCOUNTING_ID, null, null, true));
		employeeRepository.save(new Employee(OTHER_EMPLOYEE_ID, null, null, false));
		expenseClaimJpaRepository.deleteAll();
	}

	@前提("今日は {日付} である")
	public void todayIs(LocalDate today) {
		this.today = today;
		clock.setToday(today);
	}

	@前提("申請者が {金額} の {種別} を申請した")
	public void applicantSubmitted(Money amount, ExpenseType type) {
		submit(amount, type);
		assertSucceeded();
	}

	@もし("申請者が {金額} の {種別} を申請する")
	public void applicantSubmits(Money amount, ExpenseType type) {
		submit(amount, type);
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する")
	public void applicantSubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		submit(DEFAULT_TYPE, amount, incurredOn, receiptAttached);
	}

	@前提("申請者が {日付} に、発生日 {日付} で申請した")
	public void applicantSubmittedOn(LocalDate submittedOn, LocalDate incurredOn) {
		clock.setToday(submittedOn);
		try {
			submit(DEFAULT_TYPE, DEFAULT_AMOUNT, incurredOn, DEFAULT_RECEIPT_ATTACHED);
		} finally {
			clock.setToday(today);
		}
		assertSucceeded();
	}

	@前提("{役割}が経費申請を差し戻した")
	public void approverSentBack(ApproverRole role) {
		operate("/send-back", employeeOf(role));
		assertSucceeded();
	}

	@もし("{役割}が経費申請を差し戻す")
	public void approverSendsBack(ApproverRole role) {
		operate("/send-back", employeeOf(role));
	}

	@前提("申請者が {金額} の {種別} で再申請した")
	public void applicantResubmitted(Money amount, ExpenseType type) {
		resubmit(APPLICANT_ID, type, amount, today, DEFAULT_RECEIPT_ATTACHED);
		assertSucceeded();
	}

	@もし("申請者が {金額} の {種別} で再申請する")
	public void applicantResubmits(Money amount, ExpenseType type) {
		resubmit(APPLICANT_ID, type, amount, today, DEFAULT_RECEIPT_ATTACHED);
	}

	@もし("申請者でない社員が {金額} の {種別} で再申請する")
	public void nonApplicantResubmits(Money amount, ExpenseType type) {
		resubmit(OTHER_EMPLOYEE_ID, type, amount, today, DEFAULT_RECEIPT_ATTACHED);
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する")
	public void applicantResubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		resubmit(APPLICANT_ID, DEFAULT_TYPE, amount, incurredOn, receiptAttached);
	}

	@前提("申請者が経費申請を取り下げた")
	public void applicantWithdrew() {
		operate("/withdrawal", APPLICANT_ID);
		assertSucceeded();
	}

	@もし("申請者が経費申請を取り下げる")
	public void applicantWithdraws() {
		operate("/withdrawal", APPLICANT_ID);
	}

	@もし("申請者でない社員が経費申請を取り下げる")
	public void nonApplicantWithdraws() {
		operate("/withdrawal", OTHER_EMPLOYEE_ID);
	}

	@前提("{役割}が経費申請を精算した")
	public void approverSettled(ApproverRole role) {
		operate("/settlement", employeeOf(role));
		assertSucceeded();
	}

	@もし("{役割}が経費申請を精算する")
	public void approverSettles(ApproverRole role) {
		operate("/settlement", employeeOf(role));
	}

	@前提("{役割}が経費申請を承認した")
	public void approverApproved(ApproverRole role) {
		operate("/approval", employeeOf(role));
		assertSucceeded();
	}

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		operate("/approval", employeeOf(role));
	}

	@ならば("経費申請は承認済みになる")
	public void claimIsApproved() {
		assertStatus(ClaimStatus.APPROVED);
	}

	@ならば("経費申請は{役割}の承認待ちになる")
	public void claimIsPendingApprovalBy(ApproverRole role) {
		assertPendingApprovalBy(role);
	}

	@ならば("承認ルートは {承認ルート} になる")
	public void approvalRouteIs(ApprovalRoute route) {
		List<String> expected = route.roles().stream().map(Enum::name).toList();
		List<String> actual = find().get("approvalRoute").valueStream().map(JsonNode::asString).toList();
		assertThat(actual).isEqualTo(expected);
	}

	@ならば("承認は受け付けられない")
	public void approvalIsNotAllowed() {
		assertNotAllowed();
	}

	@ならば("経費申請は{役割}の承認待ちのままである")
	public void claimRemainsPendingApprovalBy(ApproverRole role) {
		assertPendingApprovalBy(role);
	}

	@ならば("経費申請は承認済みのままである")
	public void claimRemainsApproved() {
		assertStatus(ClaimStatus.APPROVED);
	}

	@ならば("申請は受け付けられる")
	public void submissionIsAccepted() {
		assertThat(lastStatus).isEqualTo(201);
		assertStatus(ClaimStatus.PENDING_APPROVAL);
	}

	@ならば("申請は{受け付けない理由}ため受け付けられない")
	public void submissionIsRejectedBecause(RejectionReason reason) {
		assertRejectedBecause(reason);
	}

	@ならば("{文面}と通知される")
	public void messageIsNotified(String message) {
		assertThat(lastStatus).isEqualTo(422);
		assertThat(lastBody.get("detail").asString()).isEqualTo(message);
	}

	@ならば("経費申請は差戻しになる")
	public void claimIsReturned() {
		assertStatus(ClaimStatus.RETURNED);
	}

	@ならば("差戻しは受け付けられない")
	public void sendBackIsNotAllowed() {
		assertNotAllowed();
	}

	@ならば("経費申請は差戻しのままである")
	public void claimRemainsReturned() {
		assertStatus(ClaimStatus.RETURNED);
	}

	@ならば("再申請は受け付けられない")
	public void resubmissionIsNotAllowed() {
		assertNotAllowed();
	}

	@ならば("再申請は受け付けられる")
	public void resubmissionIsAccepted() {
		assertThat(lastStatus).isEqualTo(200);
		assertPendingApprovalBy(ApproverRole.SUPERVISOR);
	}

	@ならば("再申請は{受け付けない理由}ため受け付けられない")
	public void resubmissionIsRejectedBecause(RejectionReason reason) {
		assertRejectedBecause(reason);
		assertStatus(ClaimStatus.RETURNED);
	}

	@ならば("経費申請は取下げ済みになる")
	public void claimIsWithdrawn() {
		assertStatus(ClaimStatus.WITHDRAWN);
	}

	@ならば("取り下げは受け付けられない")
	public void withdrawalIsNotAllowed() {
		assertNotAllowed();
	}

	@ならば("経費申請は取下げ済みのままである")
	public void claimRemainsWithdrawn() {
		assertStatus(ClaimStatus.WITHDRAWN);
	}

	@ならば("経費申請は精算済みになる")
	public void claimIsSettled() {
		assertStatus(ClaimStatus.SETTLED);
	}

	@ならば("精算は受け付けられない")
	public void settlementIsNotAllowed() {
		assertNotAllowed();
	}

	@ならば("経費申請は精算済みのままである")
	public void claimRemainsSettled() {
		assertStatus(ClaimStatus.SETTLED);
	}

	@ならば("その操作は受け付けられない")
	public void operationIsNotAllowed() {
		assertNotAllowed();
	}

	/**
	 * 役割に対応するシナリオの社員を選ぶ。承認できるかどうかは、申請 API に任せる。
	 */
	private EmployeeId employeeOf(ApproverRole role) {
		return switch (role) {
			case SUPERVISOR -> SUPERVISOR_ID;
			case DEPARTMENT_HEAD -> DEPARTMENT_HEAD_ID;
			case ACCOUNTING -> ACCOUNTING_ID;
		};
	}

	private void submit(Money amount, ExpenseType type) {
		// シナリオに記述のない発生日には、申請が受け付けられる値として今日の日付を与える
		submit(type, amount, today, DEFAULT_RECEIPT_ATTACHED);
	}

	private void submit(ExpenseType type, Money amount, LocalDate incurredOn, boolean receiptAttached) {
		send(restClient.post().uri(BASE_PATH)
				.header(EMPLOYEE_ID_HEADER, APPLICANT_ID.value())
				.contentType(MediaType.APPLICATION_JSON)
				.body(content(type, amount, incurredOn, receiptAttached))
				.retrieve().toEntity(String.class));
		if (lastStatus == 201) {
			claimId = lastBody.get("id").asString();
		}
	}

	private void resubmit(EmployeeId operatorId, ExpenseType type, Money amount, LocalDate incurredOn,
			boolean receiptAttached) {
		// シナリオに記述のない発生日には、再申請が受け付けられる値として今日の日付を与える
		send(restClient.post().uri(BASE_PATH + "/{id}/resubmission", claimId)
				.header(EMPLOYEE_ID_HEADER, operatorId.value())
				.contentType(MediaType.APPLICATION_JSON)
				.body(content(type, amount, incurredOn, receiptAttached))
				.retrieve().toEntity(String.class));
	}

	private void operate(String action, EmployeeId operatorId) {
		send(restClient.post().uri(BASE_PATH + "/{id}" + action, claimId)
				.header(EMPLOYEE_ID_HEADER, operatorId.value())
				.retrieve().toEntity(String.class));
	}

	private JsonNode find() {
		ResponseEntity<String> response = restClient.get().uri(BASE_PATH + "/{id}", claimId)
				.retrieve().toEntity(String.class);
		assertThat(response.getStatusCode().value()).isEqualTo(200);
		return jsonMapper.readTree(response.getBody());
	}

	private Map<String, Object> content(ExpenseType type, Money amount, LocalDate incurredOn,
			boolean receiptAttached) {
		Map<String, Object> content = new LinkedHashMap<>();
		content.put("type", type.name());
		content.put("amount", amount.value());
		content.put("incurredOn", incurredOn.toString());
		content.put("description", DEFAULT_DESCRIPTION);
		content.put("receiptAttached", receiptAttached);
		return content;
	}

	private void send(ResponseEntity<String> response) {
		lastStatus = response.getStatusCode().value();
		lastBody = response.getBody() == null ? null : jsonMapper.readTree(response.getBody());
	}

	private void assertSucceeded() {
		assertThat(lastStatus).as("前提の操作の応答: %s", lastBody).isBetween(200, 299);
	}

	private void assertNotAllowed() {
		assertThat(lastStatus).isEqualTo(409);
	}

	private void assertRejectedBecause(RejectionReason reason) {
		assertThat(lastStatus).isEqualTo(422);
		assertThat(lastBody.get("reason").asString()).isEqualTo(reason.name());
	}

	private void assertStatus(ClaimStatus status) {
		assertThat(find().get("status").asString()).isEqualTo(status.name());
	}

	private void assertPendingApprovalBy(ApproverRole role) {
		JsonNode claim = find();
		assertThat(claim.get("status").asString()).isEqualTo(ClaimStatus.PENDING_APPROVAL.name());
		assertThat(Optional.ofNullable(claim.get("nextApprover")).map(JsonNode::asString))
				.isEqualTo(Optional.of(role.name()));
	}
}
