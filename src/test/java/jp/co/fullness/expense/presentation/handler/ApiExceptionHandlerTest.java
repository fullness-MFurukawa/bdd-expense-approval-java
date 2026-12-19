package jp.co.fullness.expense.presentation.handler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import jp.co.fullness.expense.application.usecase.ApproveExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.FindExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.ResubmitExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SendBackExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SettleExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.SubmitExpenseClaimUseCase;
import jp.co.fullness.expense.application.usecase.WithdrawExpenseClaimUseCase;
import jp.co.fullness.expense.presentation.adapter.ClaimContentRequestAdapter;
import jp.co.fullness.expense.presentation.adapter.ExpenseClaimResponseAdapter;
import jp.co.fullness.expense.presentation.controller.ExpenseClaimController;
import jp.co.fullness.expense.shared.exception.InternalException;

/**
 * システムの内部のエラーと、扱っていない例外を、500 の Problem Details に変換することを検証する（D-072、D-097）。
 * 応答の detail は利用者に向けた固定の文面とし、原因の詳細（例外のメッセージ）を含めず、原因はログに出力する。
 *
 * <p>@WebMvcTest は @Component をスキャンしないため、コントローラが受け取るプレゼンテーション層の Adapter を
 * @Import で登録する（D-096）。
 */
@WebMvcTest(ExpenseClaimController.class)
@Import({ ClaimContentRequestAdapter.class, ExpenseClaimResponseAdapter.class })
@ExtendWith(OutputCaptureExtension.class)
class ApiExceptionHandlerTest {

	/** 原因の例外のメッセージ。応答に含まれないことを確かめる */
	private static final String CAUSE_MESSAGE = "could not execute statement [select * from expense_claim]";

	/** InternalException のメッセージ。応答に含まれないことを確かめる */
	private static final String INTERNAL_MESSAGE = "経費申請の取得に失敗した";

	/** 応答の detail に含める固定の文面（presentation.md「4. 失敗の応答」） */
	private static final String EXPECTED_DETAIL = "システムでエラーが発生したため、処理を完了できませんでした。";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private SubmitExpenseClaimUseCase submitUseCase;
	@MockitoBean
	private ApproveExpenseClaimUseCase approveUseCase;
	@MockitoBean
	private SendBackExpenseClaimUseCase sendBackUseCase;
	@MockitoBean
	private ResubmitExpenseClaimUseCase resubmitUseCase;
	@MockitoBean
	private FindExpenseClaimUseCase findUseCase;
	@MockitoBean
	private WithdrawExpenseClaimUseCase withdrawUseCase;
	@MockitoBean
	private SettleExpenseClaimUseCase settleUseCase;

	@Test
	void internalExceptionBecomesInternalServerError(CapturedOutput output) throws Exception {
		when(findUseCase.execute(any())).thenThrow(
				new InternalException(INTERNAL_MESSAGE, new RuntimeException(CAUSE_MESSAGE)));

		assertInternalServerError(output);
	}

	@Test
	void unhandledExceptionBecomesInternalServerError(CapturedOutput output) throws Exception {
		when(findUseCase.execute(any())).thenThrow(new RuntimeException(CAUSE_MESSAGE));

		assertInternalServerError(output);
	}

	private void assertInternalServerError(CapturedOutput output) throws Exception {
		MvcResult result = mockMvc.perform(get("/api/expense-claims/{id}", UUID.randomUUID()))
				.andExpect(status().isInternalServerError())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(500))
				.andExpect(jsonPath("$.title").value("Internal Server Error"))
				.andExpect(jsonPath("$.detail").value(EXPECTED_DETAIL))
				.andReturn();

		String body = result.getResponse().getContentAsString();
		assertThat(body).doesNotContain(CAUSE_MESSAGE).doesNotContain(INTERNAL_MESSAGE).doesNotContain("expense_claim");
		assertThat(output).contains("システムの内部のエラー").contains(CAUSE_MESSAGE);
	}
}
