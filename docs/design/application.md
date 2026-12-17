# アプリケーション層の設計

ユースケースの実行を記述します。クラス名、メソッド名は、対訳表（`../shared/glossary.md`）に従います。

## 1. 構成

アプリケーション層は、ユースケース（`application.usecase`）と、その実装であるインタラクター（`application.interactor`）に分けます（D-069）。ユースケースの結果を表す例外は、`application.exception` に置きます（D-071）。ユースケースの入力（Command）は `application.command` に、出力（Result）は `application.result` に、モデルの変換を担当する Adapter は `application.adapter` に置きます（D-095）。用語は、参考文献とする『Clean Architecture』に揃えます。

1つのユースケースに、1つのインターフェイスと1つのインタラクターを対応させます（D-070）。要件定義のユースケース（REQ-1 から REQ-7）と、インターフェイスとインタラクターは1対1で対応します。インターフェイスの処理は1つだけとし、名前は `execute` とします。

### ユースケース（`application.usecase`）

| ユースケース | インターフェイス | インタラクター |
|---|---|---|
| REQ-1 経費を申請する | `SubmitExpenseClaimUseCase` | `SubmitExpenseClaimInteractor` |
| REQ-2 経費申請を承認する | `ApproveExpenseClaimUseCase` | `ApproveExpenseClaimInteractor` |
| REQ-3 経費申請を差し戻す | `SendBackExpenseClaimUseCase` | `SendBackExpenseClaimInteractor` |
| REQ-4 経費申請を修正して再申請する | `ResubmitExpenseClaimUseCase` | `ResubmitExpenseClaimInteractor` |
| REQ-5 経費申請を参照する | `FindExpenseClaimUseCase` | `FindExpenseClaimInteractor` |
| REQ-6 経費申請を取り下げる | `WithdrawExpenseClaimUseCase` | `WithdrawExpenseClaimInteractor` |
| REQ-7 経費申請を精算する | `SettleExpenseClaimUseCase` | `SettleExpenseClaimInteractor` |

ユースケースのインターフェイスは、Command を受け取り、Result を返します（`ExpenseClaimResult execute(XxxExpenseClaimCommand command)`）。

### Command と Result（`application.command`、`application.result`）

Command と Result は `record` とし、項目は標準の型（文字列、数値、日付、真偽値、`UUID`、`List`）とします。ドメイン層の型は使用しません。種別、状態、役割は、列挙の値の名前（文字列）で表します。プレゼンテーション層とアプリケーション層は、Command と Result でやり取りします（D-095）。

| パッケージ | クラス | 項目 |
|---|---|---|
| `application.command` | `SubmitExpenseClaimCommand` | 操作する社員の識別子（`operatorId`）、経費申請の内容（`content`） |
| | `ApproveExpenseClaimCommand`、`SendBackExpenseClaimCommand`、`WithdrawExpenseClaimCommand`、`SettleExpenseClaimCommand` | 経費申請の識別子（`claimId`）、操作する社員の識別子 |
| | `ResubmitExpenseClaimCommand` | 経費申請の識別子、操作する社員の識別子、経費申請の内容 |
| | `FindExpenseClaimCommand` | 経費申請の識別子 |
| | `ClaimContent` | 経費申請の内容（種別、金額、発生日、摘要、領収書の有無）。申請と再申請の Command の一部とする |
| `application.result` | `ExpenseClaimResult` | 経費申請の識別子、申請者、種別、金額、発生日、摘要、領収書の有無、状態、承認ルート、次の承認者（いない場合は `null`）。すべてのユースケースで共有する |

### Adapter（`application.adapter`）

Adapter は、shared の `Adapter` を実装し、`@Component` を付けて Spring に登録します（D-095）。

| クラス | 変換 |
|---|---|
| `ClaimContentAdapter` | Command の経費申請の内容（`ClaimContent`）を、ドメイン層の型で保持する `ClaimContentValues` に変換する |
| `ExpenseClaimResultAdapter` | 経費申請（`ExpenseClaim`）を、`ExpenseClaimResult` に変換する |

`ClaimContentValues` は、`ClaimContentAdapter` の変換先の `record` です。項目は `ClaimContent` と同じで、型はドメイン層の型（`ExpenseType`、`Money` など）です。経費申請の識別子と社員の識別子は、インタラクターが値オブジェクトのコンストラクタ（`new ExpenseClaimId(...)`、`new EmployeeId(...)`）で作成します。

### 例外（`application.exception`）

| クラス | 責務 |
|---|---|
| `ExpenseClaimNotFoundException` | 経費申請が存在しない（REQ-5-E1）。ユースケースの結果の一部である。 |

プレゼンテーション層は、アプリケーション層のうち `application.usecase`、`application.command`、`application.result`、`application.exception` を参照し、`application.interactor` を参照しません（D-071、D-095）。この規則は `LayerDependencyTest` で検証します（`architecture.md`「1. 層構成」）。

### インタラクター（`application.interactor`）

インタラクターは、ドメイン層の呼び出しの順序を制御し、トランザクションを管理します（`@Service`、`@Transactional`）。それぞれ、必要なものだけを Spring から受け取ります。

| インタラクター | 受け取るもの |
|---|---|
| `SubmitExpenseClaimInteractor` | `OperatorFinder`、`ExpenseClaimRepository`、`SubmissionPolicy`、`ApprovalRoutePolicy`、`Clock`、`ClaimContentAdapter`、`ExpenseClaimResultAdapter` |
| `ApproveExpenseClaimInteractor` | `ExpenseClaimFinder`、`OperatorRoleFinder`、`ExpenseClaimRepository`、`ExpenseClaimResultAdapter` |
| `SendBackExpenseClaimInteractor` | `ExpenseClaimFinder`、`OperatorRoleFinder`、`ExpenseClaimRepository`、`ExpenseClaimResultAdapter` |
| `ResubmitExpenseClaimInteractor` | `ExpenseClaimFinder`、`OperatorFinder`、`ExpenseClaimRepository`、`SubmissionPolicy`、`ApprovalRoutePolicy`、`Clock`、`ClaimContentAdapter`、`ExpenseClaimResultAdapter` |
| `FindExpenseClaimInteractor` | `ExpenseClaimFinder`、`ExpenseClaimResultAdapter` |
| `WithdrawExpenseClaimInteractor` | `ExpenseClaimFinder`、`OperatorFinder`、`ExpenseClaimRepository`、`ExpenseClaimResultAdapter` |
| `SettleExpenseClaimInteractor` | `ExpenseClaimFinder`、`OperatorRoleFinder`、`ExpenseClaimRepository`、`ExpenseClaimResultAdapter` |

### 共通の部品（`application.interactor`）

複数のインタラクターで共通の処理は、`application.interactor` の中の共通の部品とします（D-070）。共通の部品は package-private のクラスとし、`@Component` を付けて Spring に登録します。`@Transactional` は付けず、呼び出したインタラクターのトランザクションの中で実行します。

| クラス | 処理 | 責務 | Spring から受け取るもの |
|---|---|---|---|
| `ExpenseClaimFinder` | `find(ExpenseClaimId)` | 経費申請の取得（「経費申請の取得」） | `ExpenseClaimRepository` |
| `OperatorFinder` | `find(EmployeeId)` | 操作する社員の取得（「登録されていない社員」） | `EmployeeRepository` |
| `OperatorRoleFinder` | `find(ExpenseClaim, EmployeeId)` | 操作する社員の役割の取得（「操作する社員の役割」「申請者が登録されていない経費申請」）。役割の判定は、ドメインサービスの `ApproverRoleResolver` が行う。 | `OperatorFinder`、`EmployeeRepository`、`ApproverRoleResolver` |

今日の日付の取得は1行で済むため、共通の部品にはしません。申請と再申請のインタラクターが、それぞれ時計を受け取ります。

## 2. ユースケースの実行

いずれのインタラクターも、処理の名前は `execute` です。Command の経費申請の内容は `ClaimContentAdapter` でドメイン層の値に変換し、識別子は値オブジェクトのコンストラクタで作成してから、次の手順を実行します（D-095）。

| ユースケース | インタラクター | 手順 |
|---|---|---|
| REQ-1 申請する | `SubmitExpenseClaimInteractor` | 操作する社員を取得する。今日の日付を時計から取得し、申請日として `ExpenseClaim.submit` を呼び出す。保存する。 |
| REQ-2 承認する | `ApproveExpenseClaimInteractor` | 経費申請を取得する。操作する社員の役割を取得する。役割があれば `approve` を呼び出し、保存する。 |
| REQ-3 差し戻す | `SendBackExpenseClaimInteractor` | 承認すると同じ手順で、`sendBack` を呼び出す。 |
| REQ-4 修正して再申請する | `ResubmitExpenseClaimInteractor` | 経費申請を取得する。操作する社員を取得する。今日の日付を再申請の日として、操作する社員の識別子とともに `resubmit` を呼び出す。保存する。 |
| REQ-5 参照する | `FindExpenseClaimInteractor` | 経費申請を取得する。 |
| REQ-6 取り下げる | `WithdrawExpenseClaimInteractor` | 経費申請を取得する。操作する社員を取得する。操作する社員の識別子を指定して `withdraw` を呼び出す。保存する。 |
| REQ-7 精算する | `SettleExpenseClaimInteractor` | 承認すると同じ手順で、`settle` を呼び出す。 |

いずれの処理も、処理の後の経費申請を `ExpenseClaimResultAdapter` で `ExpenseClaimResult` に変換して返します。経費申請の取得は、操作する社員の取得より先に行います。経費申請が存在しない場合は、操作する社員にかかわらず、経費申請が存在しない（404）とします。

### 経費申請の取得

`ExpenseClaimFinder` が、経費申請のリポジトリから、識別子で取得します。存在しない場合は、`ExpenseClaimNotFoundException` を送出します。

### 操作する社員の役割

承認する、差し戻す、精算する処理では、`OperatorRoleFinder` が、操作する社員と申請者を社員のリポジトリから取得し、役割の判定（`ApproverRoleResolver.resolve`）を呼び出します。判定の順序は、`domain.md`「承認者の表現」に従います。

役割なしの場合は、経費申請の処理を呼び出さずに、操作を受け付けない例外（`OperationNotAllowedException`）を送出します。

### 登録されていない社員

`OperatorFinder` は、操作する社員が登録されていない場合に、操作を受け付けない例外（`OperationNotAllowedException`）を送出します（409）。申請する処理で、申請者が登録されていない場合も同じです。この扱いは技術的な異常への対処です。インタラクターとコントローラの結合テストのシナリオで検証します（D-089）。

再申請する処理と取り下げる処理は、経費申請の処理（`resubmit`、`withdraw`）が、操作する社員が申請者本人であるかを確かめます。登録されていない社員は申請者本人ではないため、操作する社員の取得を省いても、操作を受け付けない結果は変わりません。それでも、すべてのインタラクターで処理を揃えるため、操作する社員の取得を行います（D-086）。

### 申請者が登録されていない経費申請

承認する、差し戻す、精算する処理で、経費申請の申請者が社員として登録されていない場合は、データの不整合として、`OperatorRoleFinder` がシステムの内部のエラー（`InternalException`）を送出します（500）。申請する処理で申請者の登録を確かめるため、通常の操作ではこの状況は生じません（D-064、D-072）。

### トランザクション

各インタラクターのクラスに `@Transactional` を付け、ユースケースの処理ごとにトランザクションを管理します。参照する処理（`FindExpenseClaimInteractor`）は、読み取り専用（`readOnly = true`）とします（D-063、D-070）。

### 今日の日付

今日の日付は、時計（`java.time.Clock`）から取得します。時計は、設定の `ClockConfiguration` が登録します。時計のタイムゾーンは `Asia/Tokyo` に固定し、サーバーの既定のタイムゾーンには依存させません（D-061）。インタラクターとコントローラの結合テストでは、時計を `TestClock` に差し替え、「今日は … である」のステップで日付を設定します（`testing.md`「5. ステップ定義」）。
