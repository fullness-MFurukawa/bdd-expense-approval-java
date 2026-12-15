package jp.co.fullness.expense.presentation.controller;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jp.co.fullness.expense.presentation.request.ClaimContentRequest;
import jp.co.fullness.expense.presentation.response.ExpenseClaimResponse;

/**
 * 申請 API の説明（OpenAPI）。生成される仕様の説明と応答を、このインターフェースにまとめる（presentation.md「5. OpenAPI」、D-074）。
 *
 * <p>要求の対応づけ（パス、ヘッダー、本文）と処理は、実装の {@link ExpenseClaimController} が行う。
 * 文面の用語は、要件定義とユビキタス言語に従う。業務の規則は記述せず、要件定義の番号を示す。
 */
@OpenAPIDefinition(info = @Info(title = "申請 API", version = "0.0.1"))
@Tag(name = "経費申請")
public interface ExpenseClaimApi {

	/** 失敗の応答の形式（Problem Details） */
	String PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON_VALUE;

	@Operation(summary = "経費を申請する（REQ-1）",
			description = "申請者が、経費の種別、金額、発生日、摘要、領収書の有無を指定して申請する。"
					+ "システムは申請の内容を検証し、金額と種別から承認ルートを決定して、経費申請を承認待ちの状態で登録する。"
					+ "検証の規則と承認ルートの決定の規則は、要件定義の REQ-1 に従う。")
	@ApiResponse(responseCode = "201", description = "申請を受け付けた。登録した経費申請を返す。`Location` に経費申請の URI を含む。",
			headers = @Header(name = "Location", description = "登録した経費申請の URI"),
			content = @Content(schema = @Schema(implementation = ExpenseClaimResponse.class)))
	@ApiResponse(responseCode = "400",
			description = "入力の形式に誤りがある（必須の項目の未入力、規程にない種別の指定）、または操作する社員の識別子が指定されていない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "操作を受け付けない（登録されていない社員）。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "422",
			description = "申請を受け付けない。`reason` に受け付けない理由（列挙の値の名前）、`detail` に通知する文面を含む。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ResponseEntity<ExpenseClaimResponse> submit(
			@Parameter(in = ParameterIn.HEADER, name = "X-Employee-Id", description = "操作する社員の識別子", example = "E001") String employeeId,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "経費申請の内容") ClaimContentRequest request);

	@Operation(summary = "経費申請を承認する（REQ-2）",
			description = "承認待ちの状態の経費申請を、次の承認者が承認する。"
					+ "システムは承認を記録し、承認ルートに次の承認者がいなければ、経費申請を承認済みの状態にする。"
					+ "次の承認者がいる場合は、承認待ちの状態のままとする。")
	@ApiResponse(responseCode = "200", description = "処理の後の経費申請を返す。")
	@ApiResponse(responseCode = "400", description = "操作する社員の識別子が指定されていない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "経費申請が存在しない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "操作を受け付けない（次の承認者でない、状態が異なる、登録されていない社員）。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ExpenseClaimResponse approve(
			@Parameter(in = ParameterIn.HEADER, name = "X-Employee-Id", description = "操作する社員の識別子", example = "E002") String employeeId,
			@Parameter(description = "経費申請の識別子") UUID id);

	@Operation(summary = "経費申請を差し戻す（REQ-3）",
			description = "承認待ちの状態の経費申請を、次の承認者が差し戻す。システムは、経費申請を差戻しの状態にする。")
	@ApiResponse(responseCode = "200", description = "処理の後の経費申請を返す。")
	@ApiResponse(responseCode = "400", description = "操作する社員の識別子が指定されていない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "経費申請が存在しない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "操作を受け付けない（次の承認者でない、状態が異なる、登録されていない社員）。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ExpenseClaimResponse sendBack(
			@Parameter(in = ParameterIn.HEADER, name = "X-Employee-Id", description = "操作する社員の識別子", example = "E002") String employeeId,
			@Parameter(description = "経費申請の識別子") UUID id);

	@Operation(summary = "経費申請を修正して再申請する（REQ-4）",
			description = "差戻しの状態の経費申請を、申請者が内容を修正して再申請する。"
					+ "システムは修正後の申請の内容を検証し、修正後の金額と種別から承認ルートを決定し直す。"
					+ "それまでの承認を取り消し、経費申請を承認待ちの状態にする。"
					+ "検証の規則と承認ルートの決定の規則は、要件定義の REQ-4 に従う。")
	@ApiResponse(responseCode = "200", description = "処理の後の経費申請を返す。")
	@ApiResponse(responseCode = "400",
			description = "入力の形式に誤りがある（必須の項目の未入力、規程にない種別の指定）、または操作する社員の識別子が指定されていない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "経費申請が存在しない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "操作を受け付けない（状態が異なる、申請者でない、登録されていない社員）。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "422",
			description = "申請を受け付けない。`reason` に受け付けない理由（列挙の値の名前）、`detail` に通知する文面を含む。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ExpenseClaimResponse resubmit(
			@Parameter(in = ParameterIn.HEADER, name = "X-Employee-Id", description = "操作する社員の識別子", example = "E001") String employeeId,
			@Parameter(description = "経費申請の識別子") UUID id,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "修正後の経費申請の内容") ClaimContentRequest request);

	@Operation(summary = "経費申請を参照する（REQ-5）",
			description = "指定した経費申請の内容、状態、承認ルート、次の承認者を返す。経費申請の状態は変化しない。")
	@ApiResponse(responseCode = "200", description = "経費申請を返す。")
	@ApiResponse(responseCode = "404", description = "経費申請が存在しない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ExpenseClaimResponse find(@Parameter(description = "経費申請の識別子") UUID id);

	@Operation(summary = "経費申請を取り下げる（REQ-6）",
			description = "承認待ちまたは差戻しの状態の経費申請を、申請者が取り下げる。システムは、経費申請を取下げ済みの状態にする。")
	@ApiResponse(responseCode = "200", description = "処理の後の経費申請を返す。")
	@ApiResponse(responseCode = "400", description = "操作する社員の識別子が指定されていない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "経費申請が存在しない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "操作を受け付けない（状態が異なる、申請者でない、登録されていない社員）。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ExpenseClaimResponse withdraw(
			@Parameter(in = ParameterIn.HEADER, name = "X-Employee-Id", description = "操作する社員の識別子", example = "E001") String employeeId,
			@Parameter(description = "経費申請の識別子") UUID id);

	@Operation(summary = "経費申請を精算する（REQ-7）",
			description = "承認済みの状態の経費申請を、経理が精算する。システムは、経費申請を精算済みの状態にする。")
	@ApiResponse(responseCode = "200", description = "処理の後の経費申請を返す。")
	@ApiResponse(responseCode = "400", description = "操作する社員の識別子が指定されていない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "404", description = "経費申請が存在しない。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "409", description = "操作を受け付けない（状態が異なる、経理でない、登録されていない社員）。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "500", description = "システムの内部のエラーが発生した。",
			content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
	ExpenseClaimResponse settle(
			@Parameter(in = ParameterIn.HEADER, name = "X-Employee-Id", description = "操作する社員の識別子", example = "E004") String employeeId,
			@Parameter(description = "経費申請の識別子") UUID id);
}
