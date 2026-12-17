package jp.co.fullness.expense.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.ClaimContent;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.domain.model.ApproverRole;
import jp.co.fullness.expense.domain.model.Employee;
import jp.co.fullness.expense.domain.model.EmployeeId;
import jp.co.fullness.expense.domain.model.ExpenseClaim;
import jp.co.fullness.expense.domain.model.ExpenseClaimId;
import jp.co.fullness.expense.domain.model.ExpenseType;
import jp.co.fullness.expense.domain.model.Money;
import jp.co.fullness.expense.domain.repository.EmployeeRepository;
import jp.co.fullness.expense.infrastructure.repository.EmployeeJpaRepository;
import jp.co.fullness.expense.infrastructure.repository.ExpenseClaimJpaRepository;
import jp.co.fullness.expense.steps.common.TestClock;
import jp.co.fullness.expense.steps.common.ParameterTypes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * ExpenseClaimController の結合テストのステップ定義
 * （features/presentation/controller/ExpenseClaimController.feature）。
 *
 * <p>業務の規則は記述しない。要求の送信と、応答の検証だけを行う。
 * パス、ヘッダー X-Employee-Id、要求の本文は、presentation.md「2. API」「3. 本文の形式」に従って組み立てる。
 * 前提の経費申請は、ユースケースを直接実行して作成する（HTTP を通さない）。
 * シナリオに記述のない項目には、申請が受け付けられる値を与える。
 */
public class ExpenseClaimControllerTestSteps {

	private static final String BASE_PATH = "/api/expense-claims";
	private static final String EMPLOYEE_ID_HEADER = "X-Employee-Id";

	private static final EmployeeId APPLICANT_ID = new EmployeeId("E001");
	private static final EmployeeId SUPERVISOR_ID = new EmployeeId("E002");
	private static final EmployeeId DEPARTMENT_HEAD_ID = new EmployeeId("E003");
	private static final EmployeeId ACCOUNTING_STAFF_ID = new EmployeeId("E004");
	/** 申請者でない社員（登録されている社員） */
	private static final EmployeeId NON_APPLICANT_ID = SUPERVISOR_ID;
	private static final EmployeeId UNREGISTERED_EMPLOYEE_ID = new EmployeeId("E999");
	private static final Map<ApproverRole, EmployeeId> OPERATORS = Map.of(
			ApproverRole.SUPERVISOR, SUPERVISOR_ID,
			ApproverRole.DEPARTMENT_HEAD, DEPARTMENT_HEAD_ID,
			ApproverRole.ACCOUNTING, ACCOUNTING_STAFF_ID);

	private static final ExpenseType DEFAULT_TYPE = ExpenseType.TRANSPORTATION;
	private static final Money DEFAULT_AMOUNT = new Money(3000);
	private static final String DEFAULT_DESCRIPTION = "業務のための経費";
	private static final boolean DEFAULT_RECEIPT_ATTACHED = true;
	/** 形式の誤った経費申請の識別子（UUID でない） */
	private static final String MALFORMED_ID = "not-a-uuid";

	/** 入力項目と、要求の本文の項目の名前の対応（presentation.md「3. 本文の形式」） */
	private static final Map<String, String> INPUT_ITEMS = Map.of(
			"種別", "type",
			"金額", "amount",
			"発生日", "incurredOn",
			"摘要", "description",
			"領収書の有無", "receiptAttached");

	private static final Pattern DATE = Pattern.compile("(\\d{4})年(\\d{1,2})月(\\d{1,2})日");
	private static final Pattern MONEY = Pattern.compile("(-?[\\d,]+)円");
	private static final ParameterTypes PARAMETER_TYPES = new ParameterTypes();
	private static final JsonMapper JSON = JsonMapper.builder().build();

	private final MockMvc mockMvc;
	private final TestClock clock;
	private final EmployeeRepository employeeRepository;
	private final EmployeeJpaRepository employeeJpaRepository;
	private final ExpenseClaimJpaRepository expenseClaimJpaRepository;
	private final SubmitExpenseClaimUseCase submitUseCase;
	private final ApproveExpenseClaimUseCase approveUseCase;
	private final SendBackExpenseClaimUseCase sendBackUseCase;

	/** 前提で申請した経費申請の識別子 */
	private String claimId;
	/** 最後の応答 */
	private MockHttpServletResponse response;
	/** 最後の応答の本文 */
	private JsonNode body;

	public ExpenseClaimControllerTestSteps(MockMvc mockMvc, TestClock clock, EmployeeRepository employeeRepository,
			EmployeeJpaRepository employeeJpaRepository, ExpenseClaimJpaRepository expenseClaimJpaRepository,
			SubmitExpenseClaimUseCase submitUseCase, ApproveExpenseClaimUseCase approveUseCase,
			SendBackExpenseClaimUseCase sendBackUseCase) {
		this.mockMvc = mockMvc;
		this.clock = clock;
		this.employeeRepository = employeeRepository;
		this.employeeJpaRepository = employeeJpaRepository;
		this.expenseClaimJpaRepository = expenseClaimJpaRepository;
		this.submitUseCase = submitUseCase;
		this.approveUseCase = approveUseCase;
		this.sendBackUseCase = sendBackUseCase;
	}

	/**
	 * シナリオの開始の前に、経費申請と社員の表を空にする。
	 */
	@Before
	public void clearDatabase() {
		expenseClaimJpaRepository.deleteAll();
		employeeJpaRepository.deleteAll();
	}

	// ── 前提 ──

	@前提("今日は {日付} である")
	public void todayIs(LocalDate today) {
		clock.setToday(today);
	}

	@前提("申請者と、申請者の上長、部門長、経理部門の担当者が登録されている")
	public void employeesAreRegistered() {
		employeeRepository.save(new Employee(APPLICANT_ID, SUPERVISOR_ID, DEPARTMENT_HEAD_ID, false));
		employeeRepository.save(new Employee(SUPERVISOR_ID, null, null, false));
		employeeRepository.save(new Employee(DEPARTMENT_HEAD_ID, null, null, false));
		employeeRepository.save(new Employee(ACCOUNTING_STAFF_ID, null, null, true));
	}

	@前提("申請者が {金額} の {種別} を申請した")
	public void applicantSubmitted(Money amount, ExpenseType type) {
		submitted(new ClaimContent(type, amount, today(), DEFAULT_DESCRIPTION, DEFAULT_RECEIPT_ATTACHED));
	}

	@前提("申請者が次の内容で申請した:")
	public void applicantSubmittedWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		submitted(new ClaimContent(PARAMETER_TYPES.expenseType(values.get("種別")), money(values.get("金額")),
				date(values.get("発生日")), values.get("摘要"), PARAMETER_TYPES.receiptAttached(values.get("領収書"))));
	}

	@前提("{役割}が経費申請を承認した")
	public void approverApproved(ApproverRole role) {
		approveUseCase.execute(new ExpenseClaimId(UUID.fromString(claimId)),
				OPERATORS.get(role));
	}

	@前提("{役割}が経費申請を差し戻した")
	public void approverSentBack(ApproverRole role) {
		sendBackUseCase.execute(new ExpenseClaimId(UUID.fromString(claimId)),
				OPERATORS.get(role));
	}

	// ── 申請する ──

	@もし("申請者が次の内容で申請する:")
	public void applicantSubmitsWithContent(DataTable table) {
		Map<String, String> values = table.asMap();
		submit(APPLICANT_ID, content(PARAMETER_TYPES.expenseType(values.get("種別")), money(values.get("金額")),
				date(values.get("発生日")), values.get("摘要"), PARAMETER_TYPES.receiptAttached(values.get("領収書"))));
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する")
	public void applicantSubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		submit(APPLICANT_ID, content(DEFAULT_TYPE, amount, incurredOn, DEFAULT_DESCRIPTION, receiptAttached));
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

	@もし("操作する社員を指定せずに {金額} の {種別} を申請する")
	public void submitsWithoutEmployee(Money amount, ExpenseType type) {
		send(withBody(post(BASE_PATH), content(type, amount)));
	}

	@もし("登録されていない社員が {金額} の {種別} を申請する")
	public void unregisteredEmployeeSubmits(Money amount, ExpenseType type) {
		submit(UNREGISTERED_EMPLOYEE_ID, content(type, amount));
	}

	// ── 承認する ──

	@もし("{役割}が経費申請を承認する")
	public void approverApproves(ApproverRole role) {
		operate(claimId, "/approval", OPERATORS.get(role));
	}

	@もし("上長が登録されていない経費申請を承認する")
	public void approvesUnregisteredClaim() {
		operate(unregisteredClaimId(), "/approval", SUPERVISOR_ID);
	}

	// ── 差し戻す ──

	@もし("{役割}が経費申請を差し戻す")
	public void approverSendsBack(ApproverRole role) {
		operate(claimId, "/send-back", OPERATORS.get(role));
	}

	@もし("申請者が経費申請を差し戻す")
	public void applicantSendsBack() {
		operate(claimId, "/send-back", APPLICANT_ID);
	}

	@もし("上長が登録されていない経費申請を差し戻す")
	public void sendsBackUnregisteredClaim() {
		operate(unregisteredClaimId(), "/send-back", SUPERVISOR_ID);
	}

	// ── 修正して再申請する ──

	@もし("申請者が {金額} の {種別} で再申請する")
	public void applicantResubmits(Money amount, ExpenseType type) {
		resubmit(claimId, APPLICANT_ID, content(type, amount));
	}

	@もし("申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する")
	public void applicantResubmitsWithDetails(LocalDate incurredOn, Money amount, Boolean receiptAttached) {
		resubmit(claimId, APPLICANT_ID, content(DEFAULT_TYPE, amount, incurredOn, DEFAULT_DESCRIPTION, receiptAttached));
	}

	@もし("申請者が {入力項目} を入力せずに再申請する")
	public void applicantResubmitsWithout(String item) {
		resubmit(claimId, APPLICANT_ID, contentWithout(item));
	}

	@もし("申請者でない社員が {金額} の {種別} で再申請する")
	public void nonApplicantResubmits(Money amount, ExpenseType type) {
		resubmit(claimId, NON_APPLICANT_ID, content(type, amount));
	}

	@もし("申請者が登録されていない経費申請を再申請する")
	public void resubmitsUnregisteredClaim() {
		resubmit(unregisteredClaimId(), APPLICANT_ID, defaultContent());
	}

	// ── 参照する ──

	@もし("経費申請を参照する")
	public void findsClaim() {
		send(get(BASE_PATH + "/{id}", claimId));
	}

	@もし("登録されていない経費申請を参照する")
	public void findsUnregisteredClaim() {
		send(get(BASE_PATH + "/{id}", unregisteredClaimId()));
	}

	@もし("形式の誤った識別子で経費申請を参照する")
	public void findsClaimWithMalformedId() {
		send(get(BASE_PATH + "/{id}", MALFORMED_ID));
	}

	// ── 取り下げる ──

	@もし("申請者が経費申請を取り下げる")
	public void applicantWithdraws() {
		operate(claimId, "/withdrawal", APPLICANT_ID);
	}

	@もし("申請者でない社員が経費申請を取り下げる")
	public void nonApplicantWithdraws() {
		operate(claimId, "/withdrawal", NON_APPLICANT_ID);
	}

	@もし("申請者が登録されていない経費申請を取り下げる")
	public void withdrawsUnregisteredClaim() {
		operate(unregisteredClaimId(), "/withdrawal", APPLICANT_ID);
	}

	// ── 精算する ──

	@もし("{役割}が経費申請を精算する")
	public void approverSettles(ApproverRole role) {
		operate(claimId, "/settlement", OPERATORS.get(role));
	}

	@もし("経理が登録されていない経費申請を精算する")
	public void settlesUnregisteredClaim() {
		operate(unregisteredClaimId(), "/settlement", ACCOUNTING_STAFF_ID);
	}

	// ── 応答の検証 ──

	@ならば("応答の状態コードは {int} である")
	public void responseStatusIs(int status) {
		assertThat(response.getStatus()).as("応答の本文: %s", body).isEqualTo(status);
	}

	@ならば("応答の Location は、応答の本文の経費申請を指す")
	public void locationPointsToClaim() {
		assertThat(response.getHeader(HttpHeaders.LOCATION)).isEqualTo(BASE_PATH + "/" + body.get("id").asString());
	}

	/**
	 * 表に記述した項目だけを、JSON の値として照合する。
	 */
	@ならば("応答の本文は、次の内容である:")
	public void responseBodyIs(DataTable table) {
		for (Map.Entry<String, String> item : table.asMap().entrySet()) {
			assertThat(body.has(item.getKey())).as("応答の本文に %s の項目がある", item.getKey()).isTrue();
			assertThat(body.get(item.getKey())).as("応答の本文の %s", item.getKey())
					.isEqualTo(JSON.readTree(item.getValue()));
		}
	}

	@ならば("応答の本文の id は、前提で申請した経費申請の識別子である")
	public void responseIdIsSubmittedClaimId() {
		assertThat(body.get("id").asString()).isEqualTo(claimId);
	}

	/**
	 * 形式が application/problem+json であり、status が状態コード、title が HTTP の理由句であり、
	 * type を含まないことを確かめる（presentation.md「4. 失敗の応答」、D-062）。
	 */
	@ならば("応答の本文は、状態コード {int} の Problem Details である")
	public void responseIsProblemDetails(int status) {
		responseStatusIs(status);
		assertThat(MediaType.parseMediaType(response.getContentType()))
				.matches(type -> type.isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON), "application/problem+json");
		assertThat(body.get("status").asInt()).isEqualTo(status);
		assertThat(body.get("title").asString()).isEqualTo(HttpStatus.valueOf(status).getReasonPhrase());
		assertThat(body.has("type")).as("応答の本文に type の項目がない").isFalse();
	}

	@ならば("応答の本文に {word} の項目はない")
	public void responseBodyHasNo(String item) {
		assertThat(body.has(item)).isFalse();
	}

	// ── 要求の組み立てと送信 ──

	private void submitted(ClaimContent content) {
		ExpenseClaim claim = submitUseCase.execute(APPLICANT_ID, content);
		claimId = claim.id().value().toString();
	}

	private void submit(EmployeeId operatorId, Map<String, Object> content) {
		send(withBody(post(BASE_PATH).header(EMPLOYEE_ID_HEADER, operatorId.value()), content));
	}

	private void resubmit(String id, EmployeeId operatorId, Map<String, Object> content) {
		send(withBody(post(BASE_PATH + "/{id}/resubmission", id).header(EMPLOYEE_ID_HEADER, operatorId.value()),
				content));
	}

	private void operate(String id, String action, EmployeeId operatorId) {
		send(post(BASE_PATH + "/{id}" + action, id).header(EMPLOYEE_ID_HEADER, operatorId.value()));
	}

	private MockHttpServletRequestBuilder withBody(MockHttpServletRequestBuilder request, Map<String, Object> content) {
		return request.contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(content));
	}

	private void send(MockHttpServletRequestBuilder request) {
		try {
			response = mockMvc.perform(request).andReturn().getResponse();
			String text = response.getContentAsString(StandardCharsets.UTF_8);
			body = text.isEmpty() ? null : JSON.readTree(text);
		} catch (Exception e) {
			throw new IllegalStateException("要求の送信に失敗した", e);
		}
	}

	private Map<String, Object> defaultContent() {
		return content(DEFAULT_TYPE, DEFAULT_AMOUNT);
	}

	private Map<String, Object> contentWithout(String item) {
		Map<String, Object> content = defaultContent();
		content.remove(INPUT_ITEMS.get(item));
		return content;
	}

	private Map<String, Object> content(ExpenseType type, Money amount) {
		return content(type, amount, today(), DEFAULT_DESCRIPTION, DEFAULT_RECEIPT_ATTACHED);
	}

	/**
	 * 要求の本文（presentation.md「3. 本文の形式」の経費申請の内容）を作る。
	 */
	private static Map<String, Object> content(ExpenseType type, Money amount, LocalDate incurredOn,
			String description, boolean receiptAttached) {
		Map<String, Object> content = new LinkedHashMap<>();
		content.put("type", type.name());
		content.put("amount", amount.value());
		content.put("incurredOn", incurredOn.toString());
		content.put("description", description);
		content.put("receiptAttached", receiptAttached);
		return content;
	}

	private LocalDate today() {
		return LocalDate.now(clock);
	}

	private static String unregisteredClaimId() {
		return UUID.randomUUID().toString();
	}

	private static LocalDate date(String value) {
		Matcher m = DATE.matcher(value);
		if (!m.matches()) {
			throw new IllegalArgumentException("日付の形式が正しくない: " + value);
		}
		return PARAMETER_TYPES.date(m.group(1), m.group(2), m.group(3));
	}

	private static Money money(String value) {
		Matcher m = MONEY.matcher(value);
		if (!m.matches()) {
			throw new IllegalArgumentException("金額の形式が正しくない: " + value);
		}
		return PARAMETER_TYPES.money(m.group(1));
	}
}
