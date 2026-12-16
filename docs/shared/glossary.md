# 対訳表

ユビキタス言語の用語と、実装名の対応を定めます。クラス名、属性名、メソッド名、列挙の値は、この表に従って記述します。表に無い名前が必要になった場合は、名前を付ける前に確認してください。

用語の意味は、ユビキタス言語（`ubiquitous-language.md`）に記述し、この文書には記述しません。新しい用語が必要になった場合や、用語の意味を変更する必要が生じた場合は、ユビキタス言語への追加または変更を先に確認してください。

「ユビキタス言語」の列には、ユビキタス言語の用語を記述します。この列の「—」は、実装のために設けた名前で、対応する用語がないことを表します。「Java」の列には、このプロジェクトでの実装名を記述します。「備考」の列には、実装に関する事項（型の扱い、処理の委譲、対応するフローなど）だけを記述します。

## ドメインモデル

ドメイン層（`jp.co.fullness.expense.domain`）のクラスは、エンティティと値オブジェクトを `model` に、ドメインサービスと `DomainService` を `service` に、リポジトリのインターフェースを `repository` に、例外を `exception` に配置します。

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
| — | リポジトリ | `ExpenseClaimRepository` | インターフェース。実装はインフラストラクチャ層に置く。実装のために設けた。対応する用語はない。 |
| — | リポジトリ | `EmployeeRepository` | インターフェース。実装はインフラストラクチャ層に置く。実装のために設けた。対応する用語はない。 |
| — | アノテーション | `DomainService` | ドメインサービスに付ける。Spring に依存しない。実装のために設けた。対応する用語はない。 |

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
| — | `ExpenseClaim` | `restore` | 引数は、識別子、申請者、種別、金額、発生日、摘要、領収書の有無、状態、承認ルート、承認の記録。戻り値は `ExpenseClaim`。 | `static`。保存された内容から経費申請を復元する。検証と承認ルートの決定は行わない。リポジトリの実装からだけ使用する。実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimId` | `generate` | 戻り値は、新しい `ExpenseClaimId`。 | `static`。`UUID` を生成する。実装のために設けた。対応する用語はない。 |
| 役割の判定 | `ApproverRoleResolver` | `resolve` | 引数は、操作する社員（`Employee`）、申請者（`Employee`）。戻り値は `Optional<ApproverRole>`。空は役割なしを表す。 | 判定の順序は、要件定義「6. 制約と前提」に従う。 |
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

アプリケーション層のクラスは、ユースケースのインターフェースと入力を `jp.co.fullness.expense.application.usecase` に、ユースケースの実装と、その共通の部品を `jp.co.fullness.expense.application.interactor` に、ユースケースの結果を表す例外を `jp.co.fullness.expense.application.exception` に配置します（D-069、D-071）。1つのユースケースに、1つのインターフェースと1つのインタラクターを対応させます（D-070）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `SubmitExpenseClaimUseCase` | 申請するユースケースのインターフェース（`usecase`）。実装のために設けた。対応する用語はない。REQ-1 |
| — | `ApproveExpenseClaimUseCase` | 承認するユースケースのインターフェース。REQ-2 |
| — | `SendBackExpenseClaimUseCase` | 差し戻すユースケースのインターフェース。REQ-3 |
| — | `ResubmitExpenseClaimUseCase` | 修正して再申請するユースケースのインターフェース。REQ-4 |
| — | `FindExpenseClaimUseCase` | 参照するユースケースのインターフェース。REQ-5 |
| — | `WithdrawExpenseClaimUseCase` | 取り下げるユースケースのインターフェース。REQ-6 |
| — | `SettleExpenseClaimUseCase` | 精算するユースケースのインターフェース。REQ-7 |
| — | `SubmitExpenseClaimInteractor` など | 各ユースケースの実装（`interactor`）。名前は、インターフェースの名前の `UseCase` を `Interactor` に替えたもの。`@Service`、`@Transactional` を付ける。実装のために設けた。対応する用語はない。 |
| 申請する | `SubmitExpenseClaimUseCase.execute` | 引数は、操作する社員の識別子（`EmployeeId`）、経費申請の内容（`ClaimContent`）。戻り値は `ExpenseClaim`。 |
| 承認する | `ApproveExpenseClaimUseCase.execute` | 引数は、経費申請の識別子（`ExpenseClaimId`）、操作する社員の識別子。戻り値は `ExpenseClaim`。 |
| 差し戻す | `SendBackExpenseClaimUseCase.execute` | 引数と戻り値は、承認すると同じ。 |
| 修正して再申請する | `ResubmitExpenseClaimUseCase.execute` | 引数は、経費申請の識別子、操作する社員の識別子、経費申請の内容。戻り値は `ExpenseClaim`。 |
| 参照する | `FindExpenseClaimUseCase.execute` | 引数は、経費申請の識別子。戻り値は `ExpenseClaim`。 |
| 取り下げる | `WithdrawExpenseClaimUseCase.execute` | 引数と戻り値は、承認すると同じ。 |
| 精算する | `SettleExpenseClaimUseCase.execute` | 引数と戻り値は、承認すると同じ。 |
| — | `ExpenseClaimFinder` | インタラクターの共通の部品（`interactor`、package-private）。経費申請を取得する（`find`）。存在しなければ `ExpenseClaimNotFoundException`。実装のために設けた。対応する用語はない。 |
| — | `OperatorFinder` | インタラクターの共通の部品。操作する社員を取得する（`find`）。登録されていなければ `OperationNotAllowedException`。実装のために設けた。対応する用語はない。 |
| — | `OperatorRoleFinder` | インタラクターの共通の部品。操作する社員の役割を取得する（`find`）。判定は `ApproverRoleResolver` が行う。役割なしなら `OperationNotAllowedException`。実装のために設けた。対応する用語はない。 |
| 経費申請の内容 | `ClaimContent` | `record`（`usecase`）。種別、金額、発生日、摘要、領収書の有無を保持する。 |

## インフラストラクチャ層

インフラストラクチャ層のクラスは、`jp.co.fullness.expense.infrastructure` の配下に、JPA 用のクラスを `entity` に、Spring Data JPA のインターフェースとリポジトリの実装を `repository` に、`SampleEmployeeLoader` を `initializer` に配置します（D-071）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `ExpenseClaimEntity` | 経費申請を保存する JPA 用のクラス。実装のために設けた。対応する用語はない。 |
| — | `EmployeeEntity` | 社員を保存する JPA 用のクラス。実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimJpaRepository` | Spring Data JPA のインターフェース。実装のために設けた。対応する用語はない。 |
| — | `EmployeeJpaRepository` | Spring Data JPA のインターフェース。実装のために設けた。対応する用語はない。 |
| — | `JpaExpenseClaimRepository` | `ExpenseClaimRepository` の実装。実装のために設けた。対応する用語はない。 |
| — | `JpaEmployeeRepository` | `EmployeeRepository` の実装。実装のために設けた。対応する用語はない。 |
| — | `SampleEmployeeLoader` | 起動の際に、サンプルの社員を登録する。実装のために設けた。対応する用語はない。 |

## プレゼンテーション層

プレゼンテーション層のクラスは、`jp.co.fullness.expense.presentation` の配下に、`ExpenseClaimController` と `ExpenseClaimApi` を `controller` に、`ClaimContentRequest` を `request` に、`ExpenseClaimResponse` を `response` に、`ApiExceptionHandler` を `handler` に配置します（D-071）。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `ExpenseClaimController` | 申請 API。`ExpenseClaimApi` を実装する。実装のために設けた。対応する用語はない。 |
| — | `ExpenseClaimApi` | 申請 API の説明（OpenAPI）を記述するインターフェース（`controller`）。実装のために設けた。対応する用語はない。D-074 |
| 経費申請の内容 | `ClaimContentRequest` | `record`。申請と再申請の要求の本文。 |
| — | `ExpenseClaimResponse` | `record`。応答の本文。実装のために設けた。対応する用語はない。 |
| — | `ApiExceptionHandler` | 例外を Problem Details に変換する。実装のために設けた。対応する用語はない。 |

## 設定

設定用のクラスは、`jp.co.fullness.expense.config` に配置します。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `DomainServiceConfiguration` | `DomainService` が付いたクラスを Spring に登録する。実装のために設けた。対応する用語はない。 |
| — | `ClockConfiguration` | 時計（`java.time.Clock`）を登録する。実装のために設けた。対応する用語はない。 |

## ステップ定義

ステップ定義は、テスト側の `jp.co.fullness.expense.steps.domain` の `ExpenseClaimSteps` に配置します。申請 API に対するステップ定義は、`jp.co.fullness.expense.steps.api` の `ExpenseClaimApiSteps` に配置し、同じステップ文には同じメソッド名を使用します。

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| — | `ApiCucumberTest` | 申請 API に対して .feature を実行する起動クラス（`jp.co.fullness.expense`）。実装のために設けた。対応する用語はない。 |
| — | `LayerDependencyTest` | 層の依存を検証するテスト（`jp.co.fullness.expense`、ArchUnit）。規則のメソッド名は `architecture.md`「1. 層構成」に従う。実装のために設けた。対応する用語はない。 |
| — | `CucumberSpringConfiguration` | Spring Boot を空いているポートで起動する設定（`steps.api`）。実装のために設けた。対応する用語はない。 |
| — | `TestClock` | シナリオの中で日付を設定できる時計（`steps.api`）。日付は `setToday` で設定する。実装のために設けた。対応する用語はない。 |

| 種別 | ステップ文 | メソッド名 |
|---|---|---|
| 前提 | 今日は {日付} である | `todayIs` |
| 前提 | 申請者が {金額} の {種別} を申請した | `applicantSubmitted` |
| もし | {役割}が経費申請を承認する | `approverApproves` |
| ならば | 経費申請は承認済みになる | `claimIsApproved` |
| ならば | 経費申請は{役割}の承認待ちになる | `claimIsPendingApprovalBy` |
| もし | 申請者が {金額} の {種別} を申請する | `applicantSubmits` |
| ならば | 承認ルートは {承認ルート} になる | `approvalRouteIs` |
| 前提 | {役割}が経費申請を承認した | `approverApproved` |
| ならば | 承認は受け付けられない | `approvalIsNotAllowed` |
| ならば | 経費申請は{役割}の承認待ちのままである | `claimRemainsPendingApprovalBy` |
| ならば | 経費申請は承認済みのままである | `claimRemainsApproved` |
| もし | 申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する | `applicantSubmitsWithDetails` |
| ならば | 申請は受け付けられる | `submissionIsAccepted` |
| ならば | 申請は{受け付けない理由}ため受け付けられない | `submissionIsRejectedBecause` |
| ならば | {文面}と通知される | `messageIsNotified` |
| 前提 | {役割}が経費申請を差し戻した | `approverSentBack` |
| もし | {役割}が経費申請を差し戻す | `approverSendsBack` |
| ならば | 経費申請は差戻しになる | `claimIsReturned` |
| ならば | 差戻しは受け付けられない | `sendBackIsNotAllowed` |
| ならば | 経費申請は差戻しのままである | `claimRemainsReturned` |
| 前提 | 申請者が {金額} の {種別} で再申請した | `applicantResubmitted` |
| もし | 申請者が {金額} の {種別} で再申請する | `applicantResubmits` |
| もし | 申請者でない社員が {金額} の {種別} で再申請する | `nonApplicantResubmits` |
| ならば | 再申請は受け付けられない | `resubmissionIsNotAllowed` |
| もし | 申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する | `applicantResubmitsWithDetails` |
| ならば | 再申請は受け付けられる | `resubmissionIsAccepted` |
| ならば | 再申請は{受け付けない理由}ため受け付けられない | `resubmissionIsRejectedBecause` |
| 前提 | 申請者が {日付} に、発生日 {日付} で申請した | `applicantSubmittedOn` |
| 前提 | 申請者が経費申請を取り下げた | `applicantWithdrew` |
| もし | 申請者が経費申請を取り下げる | `applicantWithdraws` |
| もし | 申請者でない社員が経費申請を取り下げる | `nonApplicantWithdraws` |
| ならば | 経費申請は取下げ済みになる | `claimIsWithdrawn` |
| ならば | 取り下げは受け付けられない | `withdrawalIsNotAllowed` |
| ならば | 経費申請は取下げ済みのままである | `claimRemainsWithdrawn` |
| 前提 | {役割}が経費申請を精算した | `approverSettled` |
| もし | {役割}が経費申請を精算する | `approverSettles` |
| ならば | 経費申請は精算済みになる | `claimIsSettled` |
| ならば | 精算は受け付けられない | `settlementIsNotAllowed` |
| ならば | 経費申請は精算済みのままである | `claimRemainsSettled` |
| ならば | その操作は受け付けられない | `operationIsNotAllowed` |
| 前提 | 経理部門に {担当者} と {担当者} がいる | `accountingStaffExist` |
| 前提 | 経理部門の {担当者} が {金額} の {種別} を申請した | `accountingStaffSubmitted` |
| もし | 経理部門の {担当者} が経費申請を承認する | `accountingStaffApproves` |
| もし | 経理部門の {担当者} が経費申請を差し戻す | `accountingStaffSendsBack` |
| もし | 経理部門の {担当者} が経費申請を精算する | `accountingStaffSettles` |
| もし | 申請者が経費申請を承認する | `applicantApproves` |
| もし | 役割のない社員が経費申請を承認する | `employeeWithoutRoleApproves` |
| もし | 申請者が経費申請を差し戻す | `applicantSendsBack` |
| もし | 役割のない社員が経費申請を差し戻す | `employeeWithoutRoleSendsBack` |
| もし | 申請者が経費申請を精算する | `applicantSettles` |
| もし | 申請者が {入力項目} を入力せずに申請する | `applicantSubmitsWithout` |
| もし | 申請者が 摘要 を空にして申請する | `applicantSubmitsWithEmptyDescription` |
| もし | 申請者が 種別 に {word} を指定して申請する | `applicantSubmitsWithUndefinedType` |
| もし | 申請者が 金額 {金額}、摘要 を空にして申請する | `applicantSubmitsWithAmountAndEmptyDescription` |
| ならば | 申請は入力の形式の誤りのため受け付けられない | `submissionIsRejectedForInvalidInput` |
| もし | 申請者が {入力項目} を入力せずに再申請する | `applicantResubmitsWithout` |
| ならば | 再申請は入力の形式の誤りのため受け付けられない | `resubmissionIsRejectedForInvalidInput` |
| 前提 | 申請者が次の内容で申請した: | `applicantSubmittedWithContent` |
| もし | 経費申請を参照する | `findsClaim` |
| ならば | 次の内容が表示される: | `claimIsDisplayed` |
| ならば | 申請の際に通知された識別子が表示される | `identifierIsDisplayed` |
| もし | 登録されていない経費申請を参照する | `findsUnregisteredClaim` |
| ならば | 経費申請が存在しないことが通知される | `claimNotFoundIsNotified` |

「再申請は受け付けられる」は、受け付けられたことに加えて、経費申請が上長の承認待ちであることを照合します。「再申請は{受け付けない理由}ため受け付けられない」は、受け付けない理由に加えて、経費申請が差戻しのままであることを照合します。シナリオアウトラインの行ごとに、続く「かつ」のステップを変えられないためです。

「経理部門に {担当者} と {担当者} がいる」から「経費申請が存在しないことが通知される」までのステップは、社員の区別または申請 API が必要なため、`@api` のシナリオだけで使用し、申請 API に対するステップ定義（`ExpenseClaimApiSteps`）だけに実装します。「申請は入力の形式の誤りのため受け付けられない」は、経費申請が登録されていないことも照合します（D-067）。

「その操作は受け付けられない」は、操作の種類によらず、操作を受け付けない例外（`OperationNotAllowedException`）が保持されていることだけを照合します。「もし <操作>」の行ごとに操作が変わるシナリオアウトラインで使用します。

### パラメータ型

パラメータ型は、テスト側の `jp.co.fullness.expense.steps.common` の `ParameterTypes` に配置します。ドメイン層と申請 API のステップ定義で共通に使用します。種別、役割、受け付けない理由の日本語の名称は、「列挙の値」の表に従って変換します。

| パラメータ型 | 受け付ける文字列 | 変換後の型 | メソッド名 |
|---|---|---|---|
| {日付} | 「2027年9月15日」の形。月と日は1桁または2桁。 | `LocalDate` | `date` |
| {金額} | 「10,000円」の形。カンマは省略できる。マイナスの符号を許す。 | `Money` | `money` |
| {種別} | 交通費、会議費、備品、交際費 | `ExpenseType` | `expenseType` |
| {役割} | 上長、部門長、経理 | `ApproverRole` | `approverRole` |
| {承認ルート} | 役割（上長、部門長、経理）を承認の順序に並べ、読点「、」で区切ったもの。例：「上長、部門長、経理」 | `ApprovalRoute` | `approvalRoute` |
| {領収書} | あり、なし | `boolean` | `receiptAttached` |
| {受け付けない理由} | 金額が下限に満たない、発生日が未来の日付である、申請期限を過ぎている、領収書が添付されていない | `RejectionReason` | `rejectionReason` |
| {文面} | 「」で囲んだ文字列。例：「金額は1円以上で入力してください。」 | `String`（「」の中だけ） | `message` |
| {担当者} | 「担当者」に英大文字1字を続けたもの。例：「担当者A」 | `String` | `accountingStaff` |
| {入力項目} | 種別、金額、発生日、摘要、領収書の有無 | `String` | `inputItem` |
