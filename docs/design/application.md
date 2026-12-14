# アプリケーション層の設計

ユースケースの実行を記述します。クラス名、メソッド名は、対訳表（`../shared/glossary.md`）に従います。

## 1. 構成

アプリケーション層は、ユースケース（`application.usecase`）と、その実装であるインタラクター（`application.interactor`）に分けます（D-069）。用語は、参考文献とする『Clean Architecture』に揃えます。

| パッケージ | クラス | 責務 |
|---|---|---|
| `jp.co.fullness.expense.application.usecase` | `ExpenseClaimUseCase` | インターフェース。要件定義のユースケース（REQ-1 から REQ-7）に対応する7つの処理を定義する。 |
| | `ClaimContent` | 経費申請の内容（種別、金額、発生日、摘要、領収書の有無）。申請と再申請の入力に使用する。 |
| | `ExpenseClaimNotFoundException` | 経費申請が存在しない（REQ-5-E1）。ユースケースの結果の一部である。 |
| `jp.co.fullness.expense.application.interactor` | `ExpenseClaimInteractor` | `ExpenseClaimUseCase` の実装。ドメイン層の呼び出しの順序を制御し、トランザクションを管理する（`@Service`、`@Transactional`）。 |

プレゼンテーション層は、`application.usecase` だけを参照し、`ExpenseClaimInteractor` を参照しません。この規則は `LayerDependencyTest` で検証します（`architecture.md`「1. 層構成」）。

`ExpenseClaimInteractor` は、次のものを使用します。いずれも Spring から受け取ります。

- 経費申請のリポジトリ（`ExpenseClaimRepository`）と、社員のリポジトリ（`EmployeeRepository`）
- 申請の検証（`SubmissionPolicy`）、承認ルートの決定（`ApprovalRoutePolicy`）、役割の判定（`ApproverRoleResolver`）
- 時計（`java.time.Clock`）

## 2. ユースケースの実行

| ユースケース | 処理 | 手順 |
|---|---|---|
| REQ-1 申請する | `submit` | 操作する社員を取得する。今日の日付を時計から取得し、申請日として `ExpenseClaim.submit` を呼び出す。保存する。 |
| REQ-2 承認する | `approve` | 経費申請を取得する。操作する社員の役割を判定する。役割があれば `approve` を呼び出し、保存する。 |
| REQ-3 差し戻す | `sendBack` | 承認すると同じ手順で、`sendBack` を呼び出す。 |
| REQ-4 修正して再申請する | `resubmit` | 経費申請を取得する。今日の日付を再申請の日として、操作する社員の識別子とともに `resubmit` を呼び出す。保存する。 |
| REQ-5 参照する | `find` | 経費申請を取得する。 |
| REQ-6 取り下げる | `withdraw` | 経費申請を取得する。操作する社員の識別子を指定して `withdraw` を呼び出す。保存する。 |
| REQ-7 精算する | `settle` | 承認すると同じ手順で、`settle` を呼び出す。 |

いずれの処理も、戻り値として処理の後の経費申請を返します。

### 経費申請の取得

経費申請のリポジトリから、識別子で取得します。存在しない場合は、`ExpenseClaimNotFoundException` を送出します。

### 操作する社員の役割

承認する、差し戻す、精算する処理では、操作する社員と申請者を社員のリポジトリから取得し、役割の判定（`ApproverRoleResolver.resolve`）を呼び出します。判定の順序は、`domain.md`「承認者の表現」に従います。

役割なしの場合は、経費申請の処理を呼び出さずに、操作を受け付けない例外（`OperationNotAllowedException`）を送出します。

### 登録されていない社員

操作する社員が登録されていない場合は、操作を受け付けない例外（`OperationNotAllowedException`）を送出します。申請する処理で、申請者が登録されていない場合も同じです。この扱いは技術的な異常への対処であり、シナリオでは確認しません（D-050）。

### 申請者が登録されていない経費申請

承認する、差し戻す、精算する処理で、経費申請の申請者が社員として登録されていない場合は、データの不整合として `IllegalStateException` を送出します（500）。申請する処理で申請者の登録を確かめるため、通常の操作ではこの状況は生じません（D-064）。

### トランザクション

`ExpenseClaimInteractor` のクラスに `@Transactional` を付け、ユースケースの処理ごとにトランザクションを管理します。参照する処理（`find`）は、読み取り専用（`readOnly = true`）とします（D-063）。

### 今日の日付

今日の日付は、時計（`java.time.Clock`）から取得します。時計は、設定の `ClockConfiguration` が登録します。時計のタイムゾーンは `Asia/Tokyo` に固定し、サーバーの既定のタイムゾーンには依存させません（D-061）。申請 API に対するシナリオでは、時計を差し替え、「今日は … である」のステップで日付を設定します。
