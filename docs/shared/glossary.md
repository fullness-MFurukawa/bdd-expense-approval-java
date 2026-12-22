# 対訳表

ユビキタス言語の用語と、実装名の対応を定めます。クラス名、属性名、メソッド名、列挙の値は、この表に従って記述します。表に無い名前が必要になった場合は、名前を付ける前に確認してください。

用語の意味は、ユビキタス言語（`ubiquitous-language.md`）に記述し、この文書には記述しません。新しい用語が必要になった場合や、用語の意味を変更する必要が生じた場合は、ユビキタス言語への追加または変更を先に確認してください。

「ユビキタス言語」の列には、ユビキタス言語の用語を記述します。この列の「—」は、実装のために設けた名前で、対応する用語がないことを表します。「Java」の列には、このプロジェクトでの実装名を記述します。「備考」の列には、実装に関する事項（型の扱い、処理の委譲、対応するフローなど）だけを記述します。

## ドメインモデル

ドメイン層（`jp.co.fullness.expense.domain`）のクラスは、エンティティと値オブジェクト、Factory の実装と組み立ての元になる値を `model` に、ドメインサービスと `DomainService` を `service` に、Factory のインターフェイスと `DomainFactory` を `factory` に、リポジトリのインターフェイスを `repository` に、例外を `exception` に配置します。

| ユビキタス言語 | 分類 | Java | 備考 |
|---|---|---|---|
| 経費申請 | エンティティ（集約ルート） | `ExpenseClaim` | 申請の内容、状態、承認ルート、承認の記録を保持する。 |
| 金額 | 値オブジェクト | `Money` | 円単位の整数を保持する。下限の検証は行わない（申請の検証で扱う）。 |
| 経費の種別 | 値オブジェクト（列挙） | `ExpenseType` | |
| 経費申請の状態 | 値オブジェクト（列挙） | `ClaimStatus` | |
| 承認者の役割 | 値オブジェクト（列挙） | `ApproverRole` | |
| 承認ルート | 値オブジェクト | `ApprovalRoute` | |
| 承認ルートの決定 | ドメインサービス | `ApprovalRoutePolicy` | |
| 申請の検証 | ドメインサービス | `SubmissionPolicy` | |
| 受け付けない理由 | 値オブジェクト（列挙） | `RejectionReason` | 通知する文面を保持する。 |
| 社員の識別子 | 値オブジェクト | `EmployeeId` | |
| 経費申請の識別子 | 値オブジェクト | `ExpenseClaimId` | `UUID` を保持する。 |
| 社員 | エンティティ | `Employee` | `record` とする。経費精算と同じ領域に置くのは、サンプルとしての簡略化である（D-043）。 |
| 役割の判定 | ドメインサービス | `ApproverRoleResolver` | |
| — | リポジトリ | `ExpenseClaimRepository` | インターフェイス。実装はインフラストラクチャ層に置く。実装のために設けた。対応する用語はない。 |
| — | リポジトリ | `EmployeeRepository` | インターフェイス。実装はインフラストラクチャ層に置く。実装のために設けた。対応する用語はない。 |
| — | アノテーション | `DomainService` | ドメインサービスに付ける。Spring に依存しない。実装のために設けた。対応する用語はない。 |
| — | アノテーション | `DomainFactory` | Factory の実装に付ける。Spring に依存しない。実装のために設けた。対応する用語はない。D-094 |
| — | Factory | `Factory` | インターフェイス（`factory`）。組み立ての元になる値 `S` から集約 `T` を組み立てる（`create`）。実装のために設けた。対応する用語はない。D-094 |
| — | Factory | `ExpenseClaimFactoryImpl` | `Factory<ExpenseClaimSnapshot, ExpenseClaim>` の実装（`model`）。経費申請を組み立てるだけとし、検証と承認ルートの決定は行わない。経費申請の復元は、この Factory を通す。インフラストラクチャ層の Adapter と、ドメイン層の単体テストのステップ定義（前提の作成）から使用する。実装のために設けた。対応する用語はない。D-094 |
| — | 値 | `ExpenseClaimSnapshot` | `record`（`model`）。経費申請の組み立ての元になる値。項目は、識別子、申請者、種別、金額、発生日、摘要、領収書の有無、状態、承認ルート、承認の記録。値を保持するだけとする。実装のために設けた。対応する用語はない。D-094 |

## 列挙の値

| ユビキタス言語 | 所属 | Java |
|---|---|---|
| 交通費 | `ExpenseType` | `TRANSPORTATION` |
| 会議費 | `ExpenseType` | `MEETING` |
| 備品 | `ExpenseType` | `EQUIPMENT` |
| 交際費 | `ExpenseType` | `ENTERTAINMENT` |
| 承認待ち | `ClaimStatus` | `PENDING_APPROVAL` |
| 差戻し | `ClaimStatus` | `RETURNED` |
| 承認済み | `ClaimStatus` | `APPROVED` |
| 精算済み | `ClaimStatus` | `SETTLED` |
| 取下げ済み | `ClaimStatus` | `WITHDRAWN` |
| 上長 | `ApproverRole` | `SUPERVISOR` |
| 部門長 | `ApproverRole` | `DEPARTMENT_HEAD` |
| 経理 | `ApproverRole` | `ACCOUNTING` |
| 金額が下限に満たない | `RejectionReason` | `AMOUNT_BELOW_MINIMUM` |
| 発生日が未来の日付である | `RejectionReason` | `INCURRED_DATE_IN_FUTURE` |
| 申請期限を過ぎている | `RejectionReason` | `DEADLINE_PASSED` |
| 領収書が添付されていない | `RejectionReason` | `RECEIPT_REQUIRED` |

## 属性

| ユビキタス言語 | 所属 | Java | 型 | 備考 |
|---|---|---|---|---|
| 申請者 | `ExpenseClaim` | `applicantId` | `EmployeeId` | |
| 種別 | `ExpenseClaim` | `type` | `ExpenseType` | |
| 金額 | `ExpenseClaim` | `amount` | `Money` | |
| 発生日 | `ExpenseClaim` | `incurredOn` | `LocalDate` | |
| 摘要 | `ExpenseClaim` | `description` | `String` | |
| 領収書の有無 | `ExpenseClaim` | `receiptAttached` | `boolean` | |
| 状態 | `ExpenseClaim` | `status` | `ClaimStatus` | |
| 承認ルート | `ExpenseClaim` | `approvalRoute` | `ApprovalRoute` | |
| 承認の記録 | `ExpenseClaim` | `approvedRoles` | `List<ApproverRole>` | |
| 経費申請の識別子 | `ExpenseClaim` | `id` | `ExpenseClaimId` | |
| — | `ExpenseClaimId` | `value` | `UUID` | 実装のために設けた。対応する用語はない。 |
| 社員の識別子 | `Employee` | `id` | `EmployeeId` | |
| 上長 | `Employee` | `supervisorId` | `EmployeeId` | 上長である社員の識別子を保持する。上長がいない場合は `null` とする。 |
| 部門長 | `Employee` | `departmentHeadId` | `EmployeeId` | 部門長である社員の識別子を保持する。部門長がいない場合は `null` とする。 |
| 経理部門の担当者 | `Employee` | `accountingStaff` | `boolean` | 経理部門の担当者であるかどうかを保持する。 |
| — | `Money` | `value` | `long` | 実装のために設けた。対応する用語はない。 |
| — | `EmployeeId` | `value` | `String` | 実装のために設けた。対応する用語はない。 |
| — | `ApprovalRoute` | `roles` | `List<ApproverRole>` | 承認の順序で保持する。実装のために設けた。対応する用語はない。 |
| 文面 | `RejectionReason` | `message` | `String` | 要件定義の REQ-1-E1 から REQ-1-E4 の受け入れ基準の文面と、一字一句一致させる。 |
| 受け付けない理由 | `ClaimRejectedException` | `reason` | `RejectionReason` | |

## 処理

| ユビキタス言語 | 所属 | Java | 引数と戻り値 | 備考 |
|---|---|---|---|---|
| 申請する | `ExpenseClaim` | `submit` | 引数は、申請者、種別、金額、発生日、摘要、領収書の有無、申請日、申請の検証（`SubmissionPolicy`）、承認ルートの決定（`ApprovalRoutePolicy`）。戻り値は、承認待ちの `ExpenseClaim`。 | 経費申請を生成する処理である。経費申請の識別子は、この処理の中で生成する。REQ-1 |
| 承認する | `ExpenseClaim` | `approve` | 引数は、操作する承認者の役割（`ApproverRole`）。 | REQ-2 |
| 差し戻す | `ExpenseClaim` | `sendBack` | 引数は、操作する承認者の役割（`ApproverRole`）。 | REQ-3 |
| 修正して再申請する | `ExpenseClaim` | `resubmit` | 引数は、操作する社員（`EmployeeId`）、修正後の種別、金額、発生日、摘要、領収書の有無、再申請の日、申請の検証（`SubmissionPolicy`）、承認ルートの決定（`ApprovalRoutePolicy`）。 | REQ-4 |
| 取り下げる | `ExpenseClaim` | `withdraw` | 引数は、操作する社員（`EmployeeId`）。 | REQ-6 |
| 精算する | `ExpenseClaim` | `settle` | 引数は、操作する承認者の役割（`ApproverRole`）。 | REQ-7 |
| 次の承認者 | `ExpenseClaim` | `nextApprover` | 戻り値は、次の承認者の役割。次の承認者がいない場合は、値がないことを表す。 | REQ-2、REQ-5 |
| 承認ルートの決定 | `ApprovalRoutePolicy` | `decide` | 引数は、種別（`ExpenseType`）、金額（`Money`）。戻り値は `ApprovalRoute`。 | REQ-1-B、REQ-1-A1 から REQ-1-A3、REQ-4-A1。基準額はこのクラスにまとめる。 |
| 申請の検証 | `SubmissionPolicy` | `validate` | 引数は、金額（`Money`）、発生日（`LocalDate`）、領収書の有無（`boolean`）、申請日（`LocalDate`）。戻り値はなし。受け付けない場合は `ClaimRejectedException` を送出する。 | REQ-1-E1 から REQ-1-E4、REQ-4-E3。検証の順序はこのクラスにまとめる。 |
| 次の承認者 | `ApprovalRoute` | `nextApprover` | 引数は、承認の記録（`List<ApproverRole>`）。戻り値は `Optional<ApproverRole>`。承認ルートのすべての役割が承認した場合は空。 | REQ-2。`ExpenseClaim.nextApprover` は、この処理に委ねる。 |
| — | `Money` | `isGreaterThan` | 引数は、比べる金額（`Money`）。戻り値は `boolean`。 | 基準額との比較に使用する。「以下」は、この結果の否定で表す。実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimId` | `generate` | 戻り値は、新しい `ExpenseClaimId`。 | `static`。`UUID` を生成する。実装のために設けた。対応する用語はない。 |
| 役割の判定 | `ApproverRoleResolver` | `resolve` | 引数は、操作する社員（`Employee`）、申請者（`Employee`）。戻り値は `Optional<ApproverRole>`。空は役割なしを表す。 | 判定の順序は、要件定義「6. 制約と前提」に従う。 |
| — | `ClaimRejectedException` | `reasonName` | 戻り値は、受け付けない理由の名前（`String`。`RejectionReason` の列挙の値の名前）。 | プレゼンテーション層が、`RejectionReason` を参照せずに失敗の応答を作成するために使用する。実装のために設けた。対応する用語はない。D-096 |
| — | `ExpenseClaimRepository` | `save` | 引数は、`ExpenseClaim`。 | 実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimRepository` | `findById` | 引数は、`ExpenseClaimId`。戻り値は `Optional<ExpenseClaim>`。 | 実装のために設けた。対応する用語はない。 |
| — | `EmployeeRepository` | `save` | 引数は、`Employee`。 | サンプルの社員と、テストの社員の登録に使用する。実装のために設けた。対応する用語はない。 |
| — | `EmployeeRepository` | `findById` | 引数は、`EmployeeId`。戻り値は `Optional<Employee>`。 | 実装のために設けた。対応する用語はない。 |

## 例外

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| 申請を受け付けない | `ClaimRejectedException` | 受け付けない理由（`RejectionReason`）を保持する。 |
| 操作を受け付けない | `OperationNotAllowedException` | 文面は保持しない。 |
| 経費申請が存在しない | `ExpenseClaimNotFoundException` | アプリケーション層（`application.exception`）に置く。REQ-5-E1 |
| — | `InternalException` | システムの内部のエラー（データベースへのアクセスの失敗、データの不整合）。層に属さない共通のパッケージ（`shared.exception`）に置く。業務上の失敗とは区別する。原因の例外を保持する。実装のために設けた。対応する用語はない。D-072、D-075 |

## アプリケーション層

アプリケーション層のクラスは、ユースケースのインターフェイスを `jp.co.fullness.expense.application.usecase` に、ユースケースの入力（Command）を `application.command` に、出力（Result）を `application.result` に、モデルの変換を担当する Adapter を `application.adapter` に、ユースケースの実装と、その共通の部品を `jp.co.fullness.expense.application.interactor` に、ユースケースの結果を表す例外を `jp.co.fullness.expense.application.exception` に配置します（D-069、D-071）。1つのユースケースに、1つのインターフェイスと1つのインタラクターを対応させます（D-070）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `SubmitExpenseClaimUseCase` | 申請するユースケースのインターフェイス（`usecase`）。実装のために設けた。対応する用語はない。REQ-1 |
| — | `ApproveExpenseClaimUseCase` | 承認するユースケースのインターフェイス。REQ-2 |
| — | `SendBackExpenseClaimUseCase` | 差し戻すユースケースのインターフェイス。REQ-3 |
| — | `ResubmitExpenseClaimUseCase` | 修正して再申請するユースケースのインターフェイス。REQ-4 |
| — | `FindExpenseClaimUseCase` | 参照するユースケースのインターフェイス。REQ-5 |
| — | `WithdrawExpenseClaimUseCase` | 取り下げるユースケースのインターフェイス。REQ-6 |
| — | `SettleExpenseClaimUseCase` | 精算するユースケースのインターフェイス。REQ-7 |
| — | `SubmitExpenseClaimInteractor` など | 各ユースケースの実装（`interactor`）。名前は、インターフェイスの名前の `UseCase` を `Interactor` に替えたもの。`@Service`、`@Transactional` を付ける。実装のために設けた。対応する用語はない。 |
| 申請する | `SubmitExpenseClaimUseCase.execute` | 引数は `SubmitExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| 承認する | `ApproveExpenseClaimUseCase.execute` | 引数は `ApproveExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| 差し戻す | `SendBackExpenseClaimUseCase.execute` | 引数は `SendBackExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| 修正して再申請する | `ResubmitExpenseClaimUseCase.execute` | 引数は `ResubmitExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| 参照する | `FindExpenseClaimUseCase.execute` | 引数は `FindExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| 取り下げる | `WithdrawExpenseClaimUseCase.execute` | 引数は `WithdrawExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| 精算する | `SettleExpenseClaimUseCase.execute` | 引数は `SettleExpenseClaimCommand`。戻り値は `ExpenseClaimResult`。 |
| — | `ExpenseClaimFinder` | インタラクターの共通の部品（`interactor`、package-private）。経費申請を取得する（`find`）。存在しなければ `ExpenseClaimNotFoundException`。実装のために設けた。対応する用語はない。 |
| — | `OperatorFinder` | インタラクターの共通の部品。操作する社員を取得する（`find`）。登録されていなければ `OperationNotAllowedException`。実装のために設けた。対応する用語はない。 |
| — | `OperatorRoleFinder` | インタラクターの共通の部品。操作する社員の役割を取得する（`find`）。判定は `ApproverRoleResolver` が行う。役割なしなら `OperationNotAllowedException`。実装のために設けた。対応する用語はない。 |
| 経費申請の内容 | `ClaimContent` | `record`（`command`）。種別（列挙の値の名前）、金額、発生日、摘要、領収書の有無を、標準の型で保持する。申請と再申請の Command の一部とする。D-095 |
| — | `SubmitExpenseClaimCommand` | `record`（`command`）。申請するユースケースの入力。操作する社員の識別子（`operatorId`）、経費申請の内容（`content`）。実装のために設けた。対応する用語はない。D-095 |
| — | `ApproveExpenseClaimCommand` | `record`。承認するユースケースの入力。経費申請の識別子（`claimId`）、操作する社員の識別子。実装のために設けた。対応する用語はない。D-095 |
| — | `SendBackExpenseClaimCommand` | `record`。差し戻すユースケースの入力。項目は、承認すると同じ。実装のために設けた。対応する用語はない。D-095 |
| — | `ResubmitExpenseClaimCommand` | `record`。修正して再申請するユースケースの入力。経費申請の識別子、操作する社員の識別子、経費申請の内容。実装のために設けた。対応する用語はない。D-095 |
| — | `FindExpenseClaimCommand` | `record`。参照するユースケースの入力。経費申請の識別子。実装のために設けた。対応する用語はない。D-095 |
| — | `WithdrawExpenseClaimCommand` | `record`。取り下げるユースケースの入力。項目は、承認すると同じ。実装のために設けた。対応する用語はない。D-095 |
| — | `SettleExpenseClaimCommand` | `record`。精算するユースケースの入力。項目は、承認すると同じ。実装のために設けた。対応する用語はない。D-095 |
| — | `ExpenseClaimResult` | `record`（`result`）。ユースケースの結果（経費申請の内容）。すべてのユースケースで共有する。種別、状態、役割は列挙の値の名前で、次の承認者がいない場合は `null` で表す。実装のために設けた。対応する用語はない。D-095 |
| — | `ClaimContentAdapter` | `Adapter<ClaimContent, ClaimContentValues>` の実装（`adapter`）。経費申請の内容を、ドメイン層の値に変換する。実装のために設けた。対応する用語はない。D-095 |
| — | `ClaimContentValues` | `record`（`adapter`）。経費申請の内容を、ドメイン層の型で保持する。`ClaimContentAdapter` の変換先。実装のために設けた。対応する用語はない。D-095 |
| — | `ExpenseClaimResultAdapter` | `Adapter<ExpenseClaim, ExpenseClaimResult>` の実装（`adapter`）。経費申請を、ユースケースの結果に変換する。実装のために設けた。対応する用語はない。D-095 |

## インフラストラクチャ層

インフラストラクチャ層のクラスは、`jp.co.fullness.expense.infrastructure` の配下に、Adapter を `adapter` に、JPA 用のクラスを `entity` に、Spring Data JPA のインターフェイスとリポジトリの実装を `repository` に、`SampleEmployeeLoader` を `initializer` に配置します（D-071、D-093）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `ExpenseClaimEntityAdapter` | `ExpenseClaim` と `ExpenseClaimEntity` を相互に変換する（`adapter`）。`BidirectionalAdapter` を実装する。復元は、`ExpenseClaimSnapshot` を作成し、Factory（`create`）で行う。Factory はインターフェイスの型で受け取る。実装のために設けた。対応する用語はない。D-093 |
| — | `EmployeeEntityAdapter` | `Employee` と `EmployeeEntity` を相互に変換する（`adapter`）。`BidirectionalAdapter` を実装する。実装のために設けた。対応する用語はない。D-093 |
| — | `ExpenseClaimEntity` | 経費申請を保存する JPA 用のクラス。値の保持だけを担当する。実装のために設けた。対応する用語はない。 |
| — | `EmployeeEntity` | 社員を保存する JPA 用のクラス。値の保持だけを担当する。実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimJpaRepository` | Spring Data JPA のインターフェイス。実装のために設けた。対応する用語はない。 |
| — | `EmployeeJpaRepository` | Spring Data JPA のインターフェイス。実装のために設けた。対応する用語はない。 |
| — | `JpaExpenseClaimRepository` | `ExpenseClaimRepository` の実装。実装のために設けた。対応する用語はない。 |
| — | `JpaEmployeeRepository` | `EmployeeRepository` の実装。実装のために設けた。対応する用語はない。 |
| — | `SampleEmployeeLoader` | 起動の際に、サンプルの社員を登録する。実装のために設けた。対応する用語はない。 |

## プレゼンテーション層

プレゼンテーション層のクラスは、`jp.co.fullness.expense.presentation` の配下に、`ExpenseClaimController` と `ExpenseClaimApi` を `controller` に、`ClaimContentRequest` を `request` に、`ExpenseClaimResponse` を `response` に、`ApiExceptionHandler` を `handler` に、モデルの変換を担当する Adapter を `adapter` に、要求と応答の本文で使用する列挙を `value` に配置します（D-071、D-096）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `ExpenseClaimController` | 申請 API。`ExpenseClaimApi` を実装する。実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimApi` | 申請 API の説明（OpenAPI）を記述するインターフェイス（`controller`）。実装のために設けた。対応する用語はない。D-074 |
| 経費申請の内容 | `ClaimContentRequest` | `record`。申請と再申請の要求の本文。値の保持だけを担当する。 |
| — | `ExpenseClaimResponse` | `record`。応答の本文。値の保持だけを担当する。実装のために設けた。対応する用語はない。 |
| — | `ClaimContentRequestAdapter` | `Adapter<ClaimContentRequest, ClaimContent>` の実装（`adapter`）。要求の本文を、Command の経費申請の内容に変換する。実装のために設けた。対応する用語はない。D-096 |
| — | `ExpenseClaimResponseAdapter` | `Adapter<ExpenseClaimResult, ExpenseClaimResponse>` の実装（`adapter`）。ユースケースの結果を、応答の本文に変換する。実装のために設けた。対応する用語はない。D-096 |
| 種別 | `ExpenseTypeValue` | 列挙（`value`）。要求と応答の本文の種別。値の名前と順序は `ExpenseType` と同じ。D-096 |
| 経費申請の状態 | `ClaimStatusValue` | 列挙（`value`）。応答の本文の状態。値の名前と順序は `ClaimStatus` と同じ。D-096 |
| 承認者の役割 | `ApproverRoleValue` | 列挙（`value`）。応答の本文の承認ルートと次の承認者。値の名前と順序は `ApproverRole` と同じ。D-096 |
| — | `ApiExceptionHandler` | 例外を Problem Details に変換する。実装のために設けた。対応する用語はない。 |

## 層に属さない共通のパッケージ

層に属さない共通のパッケージ（`jp.co.fullness.expense.shared`）のうち、変換のインターフェイスを `adapter` に配置します（D-093）。`InternalException` は「例外」に記述します。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `Adapter` | 変換元 `S` を変換先 `T` に変換するインターフェイス（`convert`）。各層の Adapter が実装する。実装のために設けた。対応する用語はない。D-093 |
| — | `BidirectionalAdapter` | `Adapter` を継承し、変換先 `T` から変換元 `S` を復元する（`restore`）インターフェイス。実装のために設けた。対応する用語はない。D-093 |

## 設定

設定用のクラスは、`jp.co.fullness.expense.config` に配置します。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `DomainServiceConfiguration` | `DomainService` が付いたクラスを Spring に登録する。実装のために設けた。対応する用語はない。 |
| — | `DomainFactoryConfiguration` | `DomainFactory` が付いたクラスを Spring に登録する。実装のために設けた。対応する用語はない。D-094 |
| — | `ClockConfiguration` | 時計（`java.time.Clock`）を登録する。実装のために設けた。対応する用語はない。 |

## ステップ定義

テストの構成は、`../design/testing.md` に従います。テストの対象のクラス、.feature、テストドライバ、ステップ定義を1対1に対応させ、テストドライバとステップ定義は、テストの対象のクラスと同じパッケージ（テスト側）に配置します（D-076）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `<対象のクラス>Test` | テストドライバ（`ExpenseClaimTest` など）。対象のクラスの .feature だけを実行する。実装のために設けた。対応する用語はない。 |
| — | `<対象のクラス>TestSteps` | ステップ定義（`ExpenseClaimTestSteps` など）。実装のために設けた。対応する用語はない。 |
| — | `CommonSteps` | 単体テストの共通ステップ（`steps.unit`）。実装のために設けた。対応する用語はない。 |
| — | `ScenarioContext` | 単体テストのステップ定義のクラスの間で共有する、シナリオごとの状態（`steps.unit`）。PicoContainer が注入する。実装のために設けた。対応する用語はない。 |
| — | `InteractorCommonSteps` | インタラクターの結合テストの共通ステップ（`application.interactor`）。実装のために設けた。対応する用語はない。 |
| — | `InteractorScenarioContext` | インタラクターの結合テストのステップ定義のクラスの間で共有する、シナリオごとの状態（`application.interactor`）。Spring のシナリオスコープとする。実装のために設けた。対応する用語はない。 |
| — | `RepositoryTestConfiguration` | リポジトリの実装の結合テストで、JPA と H2 を起動する設定（`infrastructure.repository`）。実装のために設けた。対応する用語はない。 |
| — | `InteractorTestConfiguration` | インタラクターの結合テストで、JPA と H2、インタラクターの実行に必要な Bean を起動する設定（`application.interactor`）。実装のために設けた。対応する用語はない。 |
| — | `ControllerTestConfiguration` | コントローラの結合テストで、アプリケーションの全体を起動し、MockMvc を使用できるようにする設定（`presentation.controller`）。実装のために設けた。対応する用語はない。 |
| — | `TestClock` | シナリオの中で日付を設定できる時計（`steps.common`）。日付は `setToday` で設定する。実装のために設けた。対応する用語はない。 |
| — | `ParameterTypes` | ステップ文のパラメータ型（`steps.common`）。実装のために設けた。対応する用語はない。 |
| — | `StepValueConverter` | ステップ文と表の値を、ドメインの値に変換する（`steps.common`）。`static` のメソッドだけを持つ。形式の誤りと不明な値は `IllegalArgumentException` とする。実装のために設けた。対応する用語はない。D-083 |
| — | `LayerDependencyTest` | 層の依存を検証するテスト（`jp.co.fullness.expense`、ArchUnit）。規則のメソッド名は `architecture.md`「1. 層構成」に従う。実装のために設けた。対応する用語はない。 |
| — | `JpaExpenseClaimRepositoryExceptionTest`、`JpaEmployeeRepositoryExceptionTest`、`OperatorRoleFinderTest`、`ApiExceptionHandlerTest`、`OpenApiDocumentationTest` | JUnit のテスト。検証の内容は `testing.md`「6. JUnit のテスト」に従う。実装のために設けた。対応する用語はない。 |

ステップ文とメソッド名の対応は、次のとおりです。同じステップ文には、定義するクラスが異なっても、同じメソッド名を使用します。

| 種別 | ステップ文 | メソッド名 | 定義するクラス |
|---|---|---|---|
| ならば | 申請は受け付けられる | `submissionIsAccepted` | `CommonSteps`、`SubmitExpenseClaimInteractorTestSteps` |
| ならば | 申請は{受け付けない理由}ため受け付けられない | `submissionIsRejectedBecause` | `CommonSteps`、`SubmitExpenseClaimInteractorTestSteps` |
| ならば | 承認ルートは {承認ルート} になる | `approvalRouteIs` | `CommonSteps` |
| 前提 | 承認ルートが {承認ルート} の経費申請がある | `claimWithApprovalRouteExists` | `ExpenseClaimTestSteps` |
| 前提 | 状態が {状態} の経費申請がある | `claimWithStatusExists` | `ExpenseClaimTestSteps` |
| 前提 | 承認の記録は {承認の記録} である | `approvedRolesAre` | `ExpenseClaimTestSteps` |
| 前提 | 経費申請の状態は {状態} である | `claimStatusIs` | `ExpenseClaimTestSteps` |
| 前提 | 経費申請の内容は {金額} の {種別} である | `claimContentIs` | `ExpenseClaimTestSteps` |
| 前提 | 経費申請の内容は、次のとおりである: | `claimContentIsAsFollows` | `ExpenseClaimTestSteps` |
| 前提 | 承認ルートの決定の結果は {承認ルート} である | `decidedApprovalRouteIs` | `ExpenseClaimTestSteps` |
| 前提 | 申請の検証は{受け付けない理由}ため受け付けない | `submissionPolicyRejectsBecause` | `ExpenseClaimTestSteps` |
| 前提 | 申請者が {金額} の {種別} で再申請した | `applicantResubmitted` | `ExpenseClaimTestSteps` |
| 前提 | {役割}が経費申請を差し戻した | `approverSentBack` | `ExpenseClaimTestSteps`、`InteractorCommonSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者が {金額} の {種別} を申請する | `applicantSubmits` | `ExpenseClaimTestSteps`、`SubmitExpenseClaimInteractorTestSteps` |
| もし | {役割}が経費申請を承認する | `approverApproves` | `ExpenseClaimTestSteps`、`ApproveExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | {役割}が経費申請を差し戻す | `approverSendsBack` | `ExpenseClaimTestSteps`、`SendBackExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者が {金額} の {種別} で再申請する | `applicantResubmits` | `ExpenseClaimTestSteps`、`ResubmitExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者でない社員が {金額} の {種別} で再申請する | `nonApplicantResubmits` | `ExpenseClaimTestSteps`、`ResubmitExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者が経費申請を取り下げる | `applicantWithdraws` | `ExpenseClaimTestSteps`、`WithdrawExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者でない社員が経費申請を取り下げる | `nonApplicantWithdraws` | `ExpenseClaimTestSteps`、`WithdrawExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | {役割}が経費申請を精算する | `approverSettles` | `ExpenseClaimTestSteps`、`SettleExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 経費申請は{役割}の承認待ちになる | `claimIsPendingApprovalBy` | `ExpenseClaimTestSteps` |
| ならば | 経費申請は{役割}の承認待ちのままである | `claimRemainsPendingApprovalBy` | `ExpenseClaimTestSteps` |
| ならば | 経費申請は{状態}になる | `claimBecomes` | `ExpenseClaimTestSteps` |
| ならば | 経費申請は{状態}のままである | `claimRemains` | `ExpenseClaimTestSteps` |
| ならば | 承認の記録は {承認の記録} になる | `approvedRolesBecome` | `ExpenseClaimTestSteps` |
| ならば | 承認の記録は {承認の記録} のままである | `approvedRolesRemain` | `ExpenseClaimTestSteps` |
| ならば | 経費申請の内容は {金額} の {種別} になる | `claimContentBecomes` | `ExpenseClaimTestSteps` |
| ならば | 経費申請の内容は {金額} の {種別} のままである | `claimContentRemains` | `ExpenseClaimTestSteps` |
| ならば | 経費申請の内容は、次のとおりになる: | `claimContentBecomesAsFollows` | `ExpenseClaimTestSteps` |
| ならば | 承認は受け付けられない | `approvalIsNotAllowed` | `ExpenseClaimTestSteps`、`ApproveExpenseClaimInteractorTestSteps` |
| ならば | 差戻しは受け付けられない | `sendBackIsNotAllowed` | `ExpenseClaimTestSteps`、`SendBackExpenseClaimInteractorTestSteps` |
| ならば | 再申請は受け付けられない | `resubmissionIsNotAllowed` | `ExpenseClaimTestSteps`、`ResubmitExpenseClaimInteractorTestSteps` |
| ならば | 取り下げは受け付けられない | `withdrawalIsNotAllowed` | `ExpenseClaimTestSteps`、`WithdrawExpenseClaimInteractorTestSteps` |
| ならば | 精算は受け付けられない | `settlementIsNotAllowed` | `ExpenseClaimTestSteps`、`SettleExpenseClaimInteractorTestSteps` |
| ならば | 再申請は{受け付けない理由}ため受け付けられない | `resubmissionIsRejectedBecause` | `ExpenseClaimTestSteps`、`ResubmitExpenseClaimInteractorTestSteps` |
| 前提 | 承認ルートは {承認ルート} である | `approvalRouteIsGiven` | `ApprovalRouteTestSteps` |
| もし | 承認の記録が {承認の記録} のときの、次の承認者を求める | `findsNextApprover` | `ApprovalRouteTestSteps` |
| ならば | 次の承認者は{役割}になる | `nextApproverIs` | `ApprovalRouteTestSteps` |
| ならば | 次の承認者はいない | `noNextApprover` | `ApprovalRouteTestSteps` |
| もし | 受け付けない理由 {受け付けない理由} の文面を求める | `findsMessage` | `RejectionReasonTestSteps` |
| ならば | 文面は {文面} になる | `messageIs` | `RejectionReasonTestSteps` |
| もし | {金額} の {種別} の承認ルートを決定する | `decidesApprovalRoute` | `ApprovalRoutePolicyTestSteps` |
| 前提 | 申請日は {日付} である | `submissionDateIs` | `SubmissionPolicyTestSteps` |
| もし | 発生日 {日付}、金額 {金額}、領収書 {領収書} の申請を検証する | `validatesSubmission` | `SubmissionPolicyTestSteps` |
| 前提 | 申請者には、上長と部門長がいる | `applicantHasSupervisorAndDepartmentHead` | `ApproverRoleResolverTestSteps` |
| 前提 | 申請者は経理部門の担当者である | `applicantIsAccountingStaff` | `ApproverRoleResolverTestSteps` |
| 前提 | 操作する社員は申請者の上長である | `operatorIsSupervisorOfApplicant` | `ApproverRoleResolverTestSteps` |
| 前提 | 操作する社員は申請者の部門長である | `operatorIsDepartmentHeadOfApplicant` | `ApproverRoleResolverTestSteps` |
| 前提 | 操作する社員は経理部門の担当者である | `operatorIsAccountingStaff` | `ApproverRoleResolverTestSteps` |
| 前提 | 操作する社員は申請者本人である | `operatorIsApplicant` | `ApproverRoleResolverTestSteps` |
| 前提 | 操作する社員は、申請者の上長、部門長、経理部門の担当者のいずれでもない | `operatorIsOtherEmployee` | `ApproverRoleResolverTestSteps` |
| もし | 役割を判定する | `resolvesRole` | `ApproverRoleResolverTestSteps` |
| ならば | 役割は{役割}になる | `roleIs` | `ApproverRoleResolverTestSteps` |
| ならば | 役割なしになる | `roleIsNone` | `ApproverRoleResolverTestSteps` |
| 前提 | 次の経費申請を保存した | `claimWasSaved` | `JpaExpenseClaimRepositoryTestSteps` |
| もし | 次の経費申請を保存する | `savesClaim` | `JpaExpenseClaimRepositoryTestSteps` |
| もし | 保存した経費申請を、次の内容に変更して保存する | `savesChangedClaim` | `JpaExpenseClaimRepositoryTestSteps` |
| もし | 保存した経費申請の識別子で、経費申請を取得する | `findsSavedClaim` | `JpaExpenseClaimRepositoryTestSteps` |
| もし | 最初に保存した経費申請の識別子で、経費申請を取得する | `findsFirstSavedClaim` | `JpaExpenseClaimRepositoryTestSteps` |
| もし | 保存していない識別子で、経費申請を取得する | `findsUnsavedClaim` | `JpaExpenseClaimRepositoryTestSteps` |
| ならば | 取得した経費申請は、保存した経費申請と同じ内容である | `retrievedClaimIsSameAsSaved` | `JpaExpenseClaimRepositoryTestSteps` |
| ならば | 取得した経費申請は、変更後の経費申請と同じ内容である | `retrievedClaimIsSameAsChanged` | `JpaExpenseClaimRepositoryTestSteps` |
| ならば | 取得した経費申請は、最初に保存した経費申請と同じ内容である | `retrievedClaimIsSameAsFirstSaved` | `JpaExpenseClaimRepositoryTestSteps` |
| ならば | 経費申請は取得できない | `claimIsNotFound` | `JpaExpenseClaimRepositoryTestSteps` |
| 前提 | 次の社員を保存した | `employeeWasSaved` | `JpaEmployeeRepositoryTestSteps` |
| もし | 次の社員を保存する | `savesEmployee` | `JpaEmployeeRepositoryTestSteps` |
| もし | 保存した社員を、次の内容に変更して保存する | `savesChangedEmployee` | `JpaEmployeeRepositoryTestSteps` |
| もし | 保存した社員の識別子で、社員を取得する | `findsSavedEmployee` | `JpaEmployeeRepositoryTestSteps` |
| もし | 最初に保存した社員の識別子で、社員を取得する | `findsFirstSavedEmployee` | `JpaEmployeeRepositoryTestSteps` |
| もし | 保存していない識別子で、社員を取得する | `findsUnsavedEmployee` | `JpaEmployeeRepositoryTestSteps` |
| ならば | 取得した社員は、保存した社員と同じ内容である | `retrievedEmployeeIsSameAsSaved` | `JpaEmployeeRepositoryTestSteps` |
| ならば | 取得した社員は、変更後の社員と同じ内容である | `retrievedEmployeeIsSameAsChanged` | `JpaEmployeeRepositoryTestSteps` |
| ならば | 取得した社員は、最初に保存した社員と同じ内容である | `retrievedEmployeeIsSameAsFirstSaved` | `JpaEmployeeRepositoryTestSteps` |
| ならば | 社員は取得できない | `employeeIsNotFound` | `JpaEmployeeRepositoryTestSteps` |
| 前提 | 今日は {日付} である | `todayIs` | `InteractorCommonSteps`、`ExpenseClaimControllerTestSteps` |
| 前提 | 申請者と、申請者の上長、部門長、経理部門の担当者が登録されている | `employeesAreRegistered` | `InteractorCommonSteps`、`ExpenseClaimControllerTestSteps` |
| 前提 | 申請者が {金額} の {種別} を申請した | `applicantSubmitted` | `InteractorCommonSteps`、`ExpenseClaimControllerTestSteps` |
| 前提 | 申請者が {日付} に、発生日 {日付} で申請した | `applicantSubmittedOn` | `InteractorCommonSteps` |
| 前提 | 申請者が次の内容で申請した: | `applicantSubmittedWithContent` | `InteractorCommonSteps`、`ExpenseClaimControllerTestSteps` |
| 前提 | {役割}が経費申請を承認した | `approverApproved` | `InteractorCommonSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | その操作は受け付けられない | `operationIsNotAllowed` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請は{役割}の承認待ちである | `registeredClaimIsPendingApprovalBy` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請は承認済みである | `registeredClaimIsApproved` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請は差戻しである | `registeredClaimIsReturned` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請は取下げ済みである | `registeredClaimIsWithdrawn` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請は精算済みである | `registeredClaimIsSettled` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請の承認の記録に、{役割}の承認が加わる | `approvalIsRecordedFor` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請は変わらない | `registeredClaimIsUnchanged` | `InteractorCommonSteps` |
| ならば | 経費申請が存在しないことが通知される | `claimNotFoundIsNotified` | `InteractorCommonSteps` |
| ならば | 登録されている経費申請の承認ルートは {承認ルート} である | `registeredClaimApprovalRouteIs` | `InteractorCommonSteps` |
| もし | 申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する | `applicantSubmitsWithDetails` | `SubmitExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 登録されていない社員が {金額} の {種別} を申請する | `unregisteredEmployeeSubmits` | `SubmitExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 登録されている経費申請の申請者と内容は、申請したとおりである | `registeredClaimMatchesSubmission` | `SubmitExpenseClaimInteractorTestSteps` |
| ならば | 経費申請は登録されない | `claimIsNotRegistered` | `SubmitExpenseClaimInteractorTestSteps` |
| もし | 申請者が経費申請を承認する | `applicantApproves` | `ApproveExpenseClaimInteractorTestSteps` |
| もし | 登録されていない社員が経費申請を承認する | `unregisteredEmployeeApproves` | `ApproveExpenseClaimInteractorTestSteps` |
| もし | 上長が登録されていない経費申請を承認する | `approvesUnregisteredClaim` | `ApproveExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 承認は受け付けられる | `approvalIsAccepted` | `ApproveExpenseClaimInteractorTestSteps` |
| もし | 申請者が経費申請を差し戻す | `applicantSendsBack` | `SendBackExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 登録されていない社員が経費申請を差し戻す | `unregisteredEmployeeSendsBack` | `SendBackExpenseClaimInteractorTestSteps` |
| もし | 上長が登録されていない経費申請を差し戻す | `sendsBackUnregisteredClaim` | `SendBackExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 差戻しは受け付けられる | `sendBackIsAccepted` | `SendBackExpenseClaimInteractorTestSteps` |
| もし | 申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する | `applicantResubmitsWithDetails` | `ResubmitExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者が次の内容で再申請する: | `applicantResubmitsWithContent` | `ExpenseClaimTestSteps`、`ResubmitExpenseClaimInteractorTestSteps` |
| もし | 登録されていない社員が {金額} の {種別} で再申請する | `unregisteredEmployeeResubmits` | `ResubmitExpenseClaimInteractorTestSteps` |
| もし | 申請者が登録されていない経費申請を再申請する | `resubmitsUnregisteredClaim` | `ResubmitExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 再申請は受け付けられる | `resubmissionIsAccepted` | `ResubmitExpenseClaimInteractorTestSteps` |
| ならば | 登録されている経費申請の内容は、再申請したとおりである | `registeredClaimMatchesResubmission` | `ResubmitExpenseClaimInteractorTestSteps` |
| ならば | 登録されている経費申請の承認の記録はない | `registeredClaimHasNoApprovals` | `ResubmitExpenseClaimInteractorTestSteps` |
| もし | 経費申請を参照する | `findsClaim` | `FindExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 登録されていない経費申請を参照する | `findsUnregisteredClaim` | `FindExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 参照した経費申請は、次の内容である: | `foundClaimIs` | `FindExpenseClaimInteractorTestSteps` |
| ならば | 参照した経費申請の識別子は、申請した経費申請の識別子である | `foundClaimIdIsSubmittedId` | `FindExpenseClaimInteractorTestSteps` |
| もし | 登録されていない社員が経費申請を取り下げる | `unregisteredEmployeeWithdraws` | `WithdrawExpenseClaimInteractorTestSteps` |
| もし | 申請者が登録されていない経費申請を取り下げる | `withdrawsUnregisteredClaim` | `WithdrawExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 取り下げは受け付けられる | `withdrawalIsAccepted` | `WithdrawExpenseClaimInteractorTestSteps` |
| もし | 申請者が経費申請を精算する | `applicantSettles` | `SettleExpenseClaimInteractorTestSteps` |
| もし | 登録されていない社員が経費申請を精算する | `unregisteredEmployeeSettles` | `SettleExpenseClaimInteractorTestSteps` |
| もし | 経理が登録されていない経費申請を精算する | `settlesUnregisteredClaim` | `SettleExpenseClaimInteractorTestSteps`、`ExpenseClaimControllerTestSteps` |
| ならば | 精算は受け付けられる | `settlementIsAccepted` | `SettleExpenseClaimInteractorTestSteps` |
| もし | 申請者が次の内容で申請する: | `applicantSubmitsWithContent` | `ExpenseClaimTestSteps`、`ExpenseClaimControllerTestSteps` |
| もし | 申請者が {入力項目} を入力せずに申請する | `applicantSubmitsWithout` | `ExpenseClaimControllerTestSteps` |
| もし | 申請者が 摘要 を空にして申請する | `applicantSubmitsWithEmptyDescription` | `ExpenseClaimControllerTestSteps` |
| もし | 申請者が 種別 に {word} を指定して申請する | `applicantSubmitsWithUndefinedType` | `ExpenseClaimControllerTestSteps` |
| もし | 申請者が 金額 {金額}、摘要 を空にして申請する | `applicantSubmitsWithAmountAndEmptyDescription` | `ExpenseClaimControllerTestSteps` |
| もし | 操作する社員を指定せずに {金額} の {種別} を申請する | `submitsWithoutEmployee` | `ExpenseClaimControllerTestSteps` |
| もし | 申請者が {入力項目} を入力せずに再申請する | `applicantResubmitsWithout` | `ExpenseClaimControllerTestSteps` |
| もし | 形式の誤った識別子で経費申請を参照する | `findsClaimWithMalformedId` | `ExpenseClaimControllerTestSteps` |
| ならば | 応答の状態コードは {int} である | `responseStatusIs` | `ExpenseClaimControllerTestSteps` |
| ならば | 応答の Location は、応答の本文の経費申請を指す | `locationPointsToClaim` | `ExpenseClaimControllerTestSteps` |
| ならば | 応答の本文は、次の内容である: | `responseBodyIs` | `ExpenseClaimControllerTestSteps` |
| ならば | 応答の本文の id は、前提で申請した経費申請の識別子である | `responseIdIsSubmittedClaimId` | `ExpenseClaimControllerTestSteps` |
| ならば | 応答の本文は、状態コード {int} の Problem Details である | `responseIsProblemDetails` | `ExpenseClaimControllerTestSteps` |
| ならば | 応答の本文に {word} の項目はない | `responseBodyHasNo` | `ExpenseClaimControllerTestSteps` |

「その操作は受け付けられない」は、操作の種類によらず、操作を受け付けない例外（`OperationNotAllowedException`）が保持されていることだけを照合します。

「登録されている経費申請は変わらない」は、操作の前にリポジトリから読み直した経費申請と、すべての項目が同じであることを照合します。

### パラメータ型

パラメータ型は、テスト側の `jp.co.fullness.expense.steps.common` の `ParameterTypes` に配置します。単体テストと結合テストのステップ定義で共通に使用します。変換は、同じパッケージの `StepValueConverter` が行います。表の値も、`StepValueConverter` で変換します。種別、役割、状態、受け付けない理由の日本語の名称は、「列挙の値」の表に従って変換します。

| パラメータ型 | 受け付ける文字列 | 変換後の型 | メソッド名 |
|---|---|---|---|
| {日付} | 「2027年9月15日」の形。月と日は1桁または2桁。 | `LocalDate` | `date` |
| {金額} | 「10,000円」の形。カンマは省略できる。マイナスの符号を許す。 | `Money` | `money` |
| {種別} | 交通費、会議費、備品、交際費 | `ExpenseType` | `expenseType` |
| {役割} | 上長、部門長、経理 | `ApproverRole` | `approverRole` |
| {承認ルート} | 役割（上長、部門長、経理）を承認の順序に並べ、読点「、」で区切ったもの。例：「上長、部門長、経理」 | `ApprovalRoute` | `approvalRoute` |
| {承認の記録} | 「なし」、または役割を承認の順序に並べ、読点「、」で区切ったもの。例：「上長、部門長」 | `List<ApproverRole>` | `approvedRoles` |
| {状態} | 承認待ち、差戻し、承認済み、精算済み、取下げ済み | `ClaimStatus` | `claimStatus` |
| {領収書} | あり、なし | `boolean` | `receiptAttached` |
| {受け付けない理由} | 金額が下限に満たない、発生日が未来の日付である、申請期限を過ぎている、領収書が添付されていない | `RejectionReason` | `rejectionReason` |
| {文面} | 「」で囲んだ文字列。例：「金額は1円以上で入力してください。」 | `String`（「」の中だけ） | `message` |
| {入力項目} | 種別、金額、発生日、摘要、領収書の有無 | `String` | `inputItem` |
