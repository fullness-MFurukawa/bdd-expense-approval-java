package jp.co.fullness.expense.steps.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import io.cucumber.datatable.DataTable;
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
import jp.co.fullness.expense.infrastructure.repository.ExpenseClaimJpaRepository;
import jp.co.fullness.expense.steps.common.ParameterTypes;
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
	/** 申請者でない社員。経費申請に対して役割のない社員として使用する */
	private static final EmployeeId OTHER_EMPLOYEE_ID = new EmployeeId("other-employee");
	/** 経理部門の担当者（担当者A、担当者B など）の識別子の接頭辞 */
	private static final String ACCOUNTING_STAFF_ID_PREFIX = "accounting-";

	/** 状態の日本語の名称（対訳表「列挙の値」） */
	private static final Map<String, ClaimStatus> CLAIM_STATUSES = Map.of(
			"承認待ち", ClaimStatus.PENDING_APPROVAL,
			"承認済み", ClaimStatus.APPROVED,
			"差戻し", ClaimStatus.RETURNED,
			"取下げ済み", ClaimStatus.WITHDRAWN,
			"精算済み", ClaimStatus.SETTLED);
	/** 入力項目と、要求の本文の項目名 */
	private static final Map<String, String> INPUT_ITEMS = Map.of(
			"種別", "type",
			"金額", "amount",
			"発生日", "incurredOn",
			"摘要", "description",
			"領収書の有無", "receiptAttached");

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
	/** 表の値の変換に使用する */
	private final ParameterTypes parameterTypes = new ParameterTypes();

	/** 今日の日付 */
	private LocalDate today;
	/** 経費申請の識別子 */
	private String claimId;
	/** 申請の際に通知された識別子 */
	private String submittedClaimId;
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


	// ---- 段階6で追加したステップ（申請 API に対してだけ実行する） ----

	@前提("経理部門に {担当者} と {担当者} がいる")
	public void accountingStaffExist(String first, String second) {
		// 上長と部門長は、申請者と同じ社員とする
		for (String staff : List.of(first, second)) {
			employeeRepository.save(new Employee(accountingStaffId(staff), SUPERVISOR_ID, DEPARTMENT_HEAD_ID, true));
		}
	}

	@前提("経理部門の {担当者} が {金額} の {種別} を申請した")
	public void accountingStaffSubmitted(String staff, Money amount, ExpenseType type) {
		// シナリオに記述のない発生日には、申請が受け付けられる値として今日の日付を与える
		submit(accountingStaffId(staff), content(type, amount, today, DEFAULT_RECEIPT_ATTACHED));
		assertSucceeded();
	}

	@もし("経理部門の {担当者} が経費申請を承認する")
	public void accountingStaffApproves(String staff) {
		operate("/approval", accountingStaffId(staff));
	}

	@もし("経理部門の {担当者} が経費申請を差し戻す")
	public void accountingStaffSendsBack(String staff) {
		operate("/send-back", accountingStaffId(staff));
	}

	@もし("経理部門の {担当者} が経費申請を精算する")
	public void accountingStaffSettles(String staff) {
		operate("/settlement", accountingStaffId(staff));
	}

	@もし("申請者が経費申請を承認する")
	public void applicantApproves() {
		operate("/approval", APPLICANT_ID);
	}

	@もし("役割のない社員が経費申請を承認する")
	public void employeeWithoutRoleApproves() {
		operate("/approval", OTHER_EMPLOYEE_ID);
	}

	@もし("申請者が経費申請を差し戻す")
	public void applicantSendsBack() {
		operate("/send-back", APPLICANT_ID);
	}

	@もし("役割のない社員が経費申請を差し戻す")
	public void employeeWithoutRoleSendsBack() {
		operate("/send-back", OTHER_EMPLOYEE_ID);
	}

	@もし("申請者が経費申請を精算する")
	public void applicantSettles() {
		operate("/settlement", APPLICANT_ID);
	}

	@もし("申請者が {入力項目} を入力せずに申請する")
	public void applicantSubmitsWithout(String item) {
		submit(APPLICANT_ID, contentWithout(item));
	}

	@もし("申請者が 摘要 を空にして申請する")
	public void applicantSubmitsWithEmptyDescription() {
		Map<String, Object> content = defaultContent();
		content.put("description", "");
		submit(APPLICANT_ID, content);
	}

	@もし("申請者が 種別 に {word} を指定して申請する")
	public void applicantSubmitsWithUndefinedType(String type) {
		Map<String, Object> content = defaultContent();
		content.put("type", type);
		submit(APPLICANT_ID, content);
	}

	@もし("申請者が 金額 {金額}、摘要 を空にして申請する")
	public void applicantSubmitsWithAmountAndEmptyDescription(Money amount) {
		Map<String, Object> content = defaultContent();
		content.put("amount", amount.value());
		content.put("description", "");
		submit(APPLICANT_ID, content);
	}

	@ならば("申請は入力の形式の誤りのため受け付けられない")
	public void submissionIsRejectedForInvalidInput() {
		assertThat(lastStatus).isEqualTo(400);
		// 経費申請が登録されていないことを確かめる。申請 API には一覧を取得する手段がないため、保存された件数を見る
		assertThat(expenseClaimJpaRepository.count()).isZero();
	}

	@もし("申請者が {入力項目} を入力せずに再申請する")
	public void applicantResubmitsWithout(String item) {
		resubmit(APPLICANT_ID, contentWithout(item));
	}

	@ならば("再申請は入力の形式の誤りのため受け付けられない")
	public void resubmissionIsRejectedForInvalidInput() {
		assertThat(lastStatus).isEqualTo(400);
	}

	@前提("申請者が次の内容で申請した:")
	public void applicantSubmittedWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		submit(APPLICANT_ID, content(
				parameterTypes.expenseType(values.get("種別")),
				parameterTypes.money(values.get("金額").replace("円", "")),
				date(values.get("発生日")),
				values.get("摘要"),
				parameterTypes.receiptAttached(values.get("領収書"))));
		assertSucceeded();
	}

	@もし("経費申請を参照する")
	public void findsClaim() {
		send(restClient.get().uri(BASE_PATH + "/{id}", claimId).retrieve().toEntity(String.class));
	}

	@ならば("次の内容が表示される:")
	public void claimIsDisplayed(DataTable table) {
		Map<String, String> expected = table.asMap();
		assertThat(lastStatus).isEqualTo(200);
		assertThat(expected.get("申請者")).isEqualTo("申請者");
		assertThat(lastBody.get("applicantId").asString()).isEqualTo(APPLICANT_ID.value());
		assertThat(lastBody.get("type").asString())
				.isEqualTo(parameterTypes.expenseType(expected.get("種別")).name());
		assertThat(lastBody.get("amount").asLong())
				.isEqualTo(parameterTypes.money(expected.get("金額").replace("円", "")).value());
		assertThat(lastBody.get("incurredOn").asString()).isEqualTo(date(expected.get("発生日")).toString());
		assertThat(lastBody.get("description").asString()).isEqualTo(expected.get("摘要"));
		assertThat(lastBody.get("receiptAttached").asBoolean())
				.isEqualTo(parameterTypes.receiptAttached(expected.get("領収書")));
		assertThat(lastBody.get("status").asString()).isEqualTo(CLAIM_STATUSES.get(expected.get("状態")).name());
		assertThat(lastBody.get("approvalRoute").valueStream().map(JsonNode::asString).toList())
				.isEqualTo(parameterTypes.approvalRoute(expected.get("承認ルート")).roles().stream()
						.map(Enum::name).toList());
		assertThat(lastBody.get("nextApprover").asString())
				.isEqualTo(parameterTypes.approverRole(expected.get("次の承認者")).name());
	}

	@ならば("申請の際に通知された識別子が表示される")
	public void identifierIsDisplayed() {
		assertThat(lastStatus).isEqualTo(200);
		assertThat(lastBody.get("id").asString()).isEqualTo(submittedClaimId);
	}

	@もし("登録されていない経費申請を参照する")
	public void findsUnregisteredClaim() {
		claimId = UUID.randomUUID().toString();
		findsClaim();
	}

	@ならば("経費申請が存在しないことが通知される")
	public void claimNotFoundIsNotified() {
		assertThat(lastStatus).isEqualTo(404);
	}

	/**
	 * 「2027年9月10日」の形の日付を変換する。
	 */
	private LocalDate date(String text) {
		String[] parts = text.split("[年月日]");
		return parameterTypes.date(parts[0], parts[1], parts[2]);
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
		submit(APPLICANT_ID, content(type, amount, incurredOn, receiptAttached));
	}

	private void submit(EmployeeId applicantId, Map<String, Object> content) {
		send(restClient.post().uri(BASE_PATH)
				.header(EMPLOYEE_ID_HEADER, applicantId.value())
				.contentType(MediaType.APPLICATION_JSON)
				.body(content)
				.retrieve().toEntity(String.class));
		if (lastStatus == 201) {
			claimId = lastBody.get("id").asString();
			submittedClaimId = claimId;
		}
	}

	private void resubmit(EmployeeId operatorId, ExpenseType type, Money amount, LocalDate incurredOn,
			boolean receiptAttached) {
		// シナリオに記述のない発生日には、再申請が受け付けられる値として今日の日付を与える
		resubmit(operatorId, content(type, amount, incurredOn, receiptAttached));
	}

	private void resubmit(EmployeeId operatorId, Map<String, Object> content) {
		send(restClient.post().uri(BASE_PATH + "/{id}/resubmission", claimId)
				.header(EMPLOYEE_ID_HEADER, operatorId.value())
				.contentType(MediaType.APPLICATION_JSON)
				.body(content)
				.retrieve().toEntity(String.class));
	}

	/**
	 * シナリオに記述のない項目に、申請が受け付けられる値を与えた本文を作る。
	 */
	private Map<String, Object> defaultContent() {
		return content(DEFAULT_TYPE, DEFAULT_AMOUNT, today, DEFAULT_RECEIPT_ATTACHED);
	}

	private Map<String, Object> contentWithout(String item) {
		Map<String, Object> content = defaultContent();
		content.remove(INPUT_ITEMS.get(item));
		return content;
	}

	/**
	 * 担当者A、担当者B などに対応する社員の識別子を返す。ヘッダーで送るため、英数字だけにする（例：accounting-a）。
	 */
	private static EmployeeId accountingStaffId(String staff) {
		return new EmployeeId(ACCOUNTING_STAFF_ID_PREFIX + staff.substring(staff.length() - 1).toLowerCase());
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
		return content(type, amount, incurredOn, DEFAULT_DESCRIPTION, receiptAttached);
	}

	private Map<String, Object> content(ExpenseType type, Money amount, LocalDate incurredOn, String description,
			boolean receiptAttached) {
		Map<String, Object> content = new LinkedHashMap<>();
		content.put("type", type.name());
		content.put("amount", amount.value());
		content.put("incurredOn", incurredOn.toString());
		content.put("description", description);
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
