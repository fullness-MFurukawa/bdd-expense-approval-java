package jp.co.fullness.expense.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;

/**
 * 生成された申請 API の仕様（OpenAPI）と、Swagger UI を検証する（presentation.md「5. OpenAPI」、D-074）。
 *
 * <p>操作ごとの応答の状態コードは、現在の実装の状態コード（presentation.md「4. 失敗の応答」）と一致させる。
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

	private static final String CLAIMS = "/api/expense-claims";
	private static final String CLAIM = "/api/expense-claims/{id}";
	private static final String FIND = "get " + CLAIM;
	private static final String SUBMIT = "post " + CLAIMS;
	private static final String RESUBMIT = "post " + CLAIM + "/resubmission";

	/** 操作（HTTP メソッドとパス）ごとの、応答の状態コード */
	private static final Map<String, Set<String>> RESPONSES = Map.of(
			SUBMIT, Set.of("201", "400", "409", "422", "500"),
			"post " + CLAIM + "/approval", Set.of("200", "400", "404", "409", "500"),
			"post " + CLAIM + "/send-back", Set.of("200", "400", "404", "409", "500"),
			RESUBMIT, Set.of("200", "400", "404", "409", "422", "500"),
			FIND, Set.of("200", "404", "500"),
			"post " + CLAIM + "/withdrawal", Set.of("200", "400", "404", "409", "500"),
			"post " + CLAIM + "/settlement", Set.of("200", "400", "404", "409", "500"));

	@Autowired
	private MockMvc mockMvc;

	private DocumentContext spec;

	@BeforeEach
	void fetchSpec() throws Exception {
		String body = mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		spec = JsonPath.parse(body);
	}

	@Test
	void containsSevenOperationsWithTheirResponses() {
		Map<String, Map<String, Object>> paths = spec.read("$.paths");
		int operations = paths.values().stream().mapToInt(Map::size).sum();
		assertThat(operations).isEqualTo(7);

		RESPONSES.forEach((operation, codes) -> {
			Map<String, Object> responses = spec.read(path(operation) + ".responses");
			assertThat(responses.keySet()).as(operation).isEqualTo(codes);
			assertThat((String) spec.read(path(operation) + ".summary")).as(operation).isNotBlank();
			assertThat((String) spec.read(path(operation) + ".description")).as(operation).isNotBlank();
		});
	}

	@Test
	void operationsExceptFindRequireEmployeeIdHeader() {
		RESPONSES.keySet().forEach(operation -> {
			List<Boolean> required = spec.read(path(operation)
					+ ".parameters[?(@.in == 'header' && @.name == 'X-Employee-Id')].required");
			assertThat(required).as(operation).isEqualTo(operation.equals(FIND) ? List.of() : List.of(true));
		});
	}

	@Test
	void submitAndResubmitTakeClaimContent() {
		for (String operation : List.of(SUBMIT, RESUBMIT)) {
			String ref = spec.read(path(operation) + ".requestBody.content['application/json'].schema.$ref");
			assertThat(ref).as(operation).endsWith("/ClaimContentRequest");
		}
	}

	@Test
	void successResponsesReturnExpenseClaim() {
		RESPONSES.forEach((operation, codes) -> {
			String success = codes.contains("201") ? "201" : "200";
			String ref = spec.read(path(operation) + ".responses['" + success
					+ "'].content['application/json'].schema.$ref");
			assertThat(ref).as(operation).endsWith("/ExpenseClaimResponse");
		});
		Map<String, Object> headers = spec.read(path(SUBMIT) + ".responses['201'].headers");
		assertThat(headers).containsKey("Location");
	}

	@Test
	void failureResponsesAreProblemDetails() {
		RESPONSES.forEach((operation, codes) -> codes.stream()
				.filter(code -> code.startsWith("4") || code.startsWith("5"))
				.forEach(code -> {
					String ref = spec.read(path(operation) + ".responses['" + code
							+ "'].content['application/problem+json'].schema.$ref");
					assertThat(ref).as(operation + " " + code).endsWith("/ProblemDetail");
				}));
	}

	@Test
	void swaggerUiIsAvailable() throws Exception {
		mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
	}

	private static String path(String operation) {
		String[] parts = operation.split(" ");
		return "$.paths['" + parts[1] + "']." + parts[0];
	}
}
