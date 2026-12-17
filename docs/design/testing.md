# テストの設計

テストの構成、層ごとのテストの水準、シナリオの書式、シナリオを作成する対象、ステップ定義の構成、JUnit のテストに残すものを記述します。設計の判断は開発者が行い、AI はこの文書に従います。判断の理由は `decisions.md` に記録します。

## 1. テストの構成

テストの対象のクラス、.feature、テストドライバ、ステップ定義を1対1に対応させます。配置は、`src/main` のパッケージに揃えます（D-076）。

| 要素 | 配置と名前 | 例 |
|---|---|---|
| テストの対象のクラス | `src/main/java` のパッケージ | `jp.co.fullness.expense.domain.model.ExpenseClaim` |
| .feature | `features/` の配下に、パッケージと同じフォルダを作成し、`<対象のクラス>.feature` とする | `features/domain/model/ExpenseClaim.feature` |
| テストドライバ | 対象のクラスと同じパッケージ（`src/test/java`）に、`<対象のクラス>Test` とする | `jp.co.fullness.expense.domain.model.ExpenseClaimTest` |
| ステップ定義 | テストドライバと同じパッケージに、`<対象のクラス>TestSteps` とする | `jp.co.fullness.expense.domain.model.ExpenseClaimTestSteps` |

テストドライバは、JUnit Platform の `@Suite` で、`@SelectFile` に指定した1つの .feature だけを実行します。glue には、テストドライバのパッケージと `jp.co.fullness.expense.steps.common` を指定します。単体テストのテストドライバは、`jp.co.fullness.expense.steps.unit` も加えます。

| 層 | テストの対象のクラス | 水準 | タグ |
|---|---|---|---|
| ドメイン層（`domain.model`） | `ExpenseClaim`、`ApprovalRoute`、`RejectionReason` | 単体テスト | `@unit` |
| ドメイン層（`domain.service`） | `ApprovalRoutePolicy`、`SubmissionPolicy`、`ApproverRoleResolver` | 単体テスト | `@unit` |
| インフラストラクチャ層（`infrastructure.repository`） | `JpaExpenseClaimRepository`、`JpaEmployeeRepository` | 結合テスト | `@integration` |
| アプリケーション層（`application.interactor`） | `SubmitExpenseClaimInteractor`、`ApproveExpenseClaimInteractor`、`SendBackExpenseClaimInteractor`、`ResubmitExpenseClaimInteractor`、`FindExpenseClaimInteractor`、`WithdrawExpenseClaimInteractor`、`SettleExpenseClaimInteractor` | 結合テスト | `@integration`、フローの番号 |
| プレゼンテーション層（`presentation.controller`） | `ExpenseClaimController` | 結合テスト | `@integration`、フローの番号 |

テスト側のパッケージ構成は、次のとおりです。

```
jp.co.fullness.expense
├── LayerDependencyTest           層の依存を検証するテスト（ArchUnit）
├── domain
│   ├── model                     ExpenseClaim、ApprovalRoute、RejectionReason のテストドライバとステップ定義
│   └── service                   ApprovalRoutePolicy、SubmissionPolicy、ApproverRoleResolver のテストドライバとステップ定義
├── application.interactor        7つのインタラクターのテストドライバとステップ定義、InteractorCommonSteps、
│                                 InteractorScenarioContext、InteractorTestConfiguration、OperatorRoleFinderTest
├── infrastructure.repository     2つのリポジトリの実装のテストドライバとステップ定義、RepositoryTestConfiguration、
│                                 JpaExpenseClaimRepositoryExceptionTest、JpaEmployeeRepositoryExceptionTest
├── presentation
│   ├── controller                ExpenseClaimController のテストドライバとステップ定義、ControllerTestConfiguration、
│   │                             OpenApiDocumentationTest
│   ├── handler                   ApiExceptionHandlerTest
│   └── value                     ValueEnumConsistencyTest
└── steps
    ├── common                    ParameterTypes、StepValueConverter、TestClock（単体テストと結合テストで共通に使用する）
    └── unit                      CommonSteps、ScenarioContext（単体テストだけで使用する）
```

段階7の申請画面のテストの構成は、段階7で定めます。

## 2. 層ごとのテストの水準

| テストの対象 | 水準 | 協調するクラス | 前提の作成方法 | ステップ定義のクラスの間の状態の共有 |
|---|---|---|---|---|
| ドメイン層 | 単体テスト | テストダブルに替える | Factory（`ExpenseClaimFactoryImpl`）で作成する | PicoContainer |
| リポジトリの実装 | 結合テスト | JPA と H2 は実物 | リポジトリの実装で保存する | なし（ステップ定義は1つのクラス） |
| インタラクター | 結合テスト | ドメイン層とリポジトリの実装は実物 | インタラクターを実行して作成する | Spring のシナリオスコープ |
| コントローラ | 結合テスト | すべての層は実物 | ユースケースを直接実行して作成する（HTTP を通さない） | なし（ステップ定義は1つのクラス） |

### ドメイン層（D-077）

- 業務処理のメソッドごとに、規則のすべての場合と、境界値を検証します。
- 協調するクラスは、テストダブルに替えます。たとえば、`ExpenseClaim` の申請する処理と再申請する処理に渡す申請の検証（`SubmissionPolicy`）と承認ルートの決定（`ApprovalRoutePolicy`）は、ステップ定義が作成するテストダブルに替えます。協調するクラスの結果（「申請の検証は領収書が添付されていないため受け付けない」「承認ルートの決定の結果は 上長、部門長 である」など）は、シナリオの前提として記述します。協調するクラスの規則は、そのクラスの .feature で検証します。
- 前提の経費申請は、Factory（`ExpenseClaimFactoryImpl`）で、状態、承認ルート、承認の記録を指定して作成します（D-094）。
- Spring と JPA を起動しません。ステップ定義のクラスの間の状態は、PicoContainer で共有します。

### リポジトリの実装（D-078）

- 公開されたメソッドごとに、実際のデータベース（H2）に対して検証します。ドメイン層のクラスと JPA 用のクラスの変換を含めて、保存した内容を同じ内容で取得できることを確かめます。
- `RepositoryTestConfiguration`（`@DataJpaTest`）が、JPA 用のクラス、Spring Data JPA のインターフェイス、リポジトリの実装と Adapter、Factory（`DomainFactoryConfiguration`）だけを起動します。サンプルの社員は登録されません。
- ステップ定義は、保存する経費申請と、照合に使用する経費申請を、どちらも Factory で作成します。そのため、Factory の組み立ての誤りは、このシナリオでは検出できません。Factory の誤りは、ドメイン層の単体テストとインタラクターの結合テストで検出します（D-094）。
- シナリオ全体のトランザクションは使用しません。保存と取得は、それぞれ別のトランザクションで実行し、取得ではデータベースから読み直した内容を照合します。照合は、すべての項目について行います。

### インタラクター（D-079）

- ドメイン層とリポジトリの実装は実物を使用し、データベースは H2 を使用します。HTTP は通しません。
- `InteractorTestConfiguration`（`@DataJpaTest`）が、リポジトリの実装と Adapter、Factory、ドメインサービス、アプリケーション層の Adapter、インタラクターとその共通の部品、`TestClock` を起動します。プレゼンテーション層と、サンプルの社員の登録は起動しません。インタラクターの `@Transactional` が、トランザクションの境界になります。
- 前提の経費申請は、申請、承認、差戻しのインタラクターを実行して作成します。シナリオの開始の前に、経費申請と社員の表を空にします。
- 受け入れ基準のフローごとに、代表的な値で検証します。規則の細かい場合と境界値は、ドメイン層の単体テストで検証するため、繰り返しません。シナリオには、要件定義のフローの番号のタグを付けます。
- 結果は、操作の結果と、リポジトリから読み直した経費申請（「登録されている経費申請」）で照合します。

### コントローラ（D-080）

- インタラクター、ドメイン層、リポジトリの実装はすべて実物を使用し、データベースは H2 を使用します。
- `ControllerTestConfiguration`（`@SpringBootTest`、`@AutoConfigureMockMvc`）が、アプリケーションの全体を起動します。サーバーは起動せず、要求は MockMvc で送信します。
- 操作（もし）は業務の言葉で記述し、パス、ヘッダー、要求の本文はステップ定義が組み立てます。結果（ならば）は、状態コード、ヘッダー、本文などの HTTP の用語で記述します。
- 前提の経費申請は、ユースケースを直接実行して作成します。シナリオの開始の前に、経費申請と社員の表を空にします。起動の際にサンプルの社員が登録されますが、表を空にするため、シナリオの結果には影響しません。
- メソッドごとに、成功の応答と、失敗の応答の種類ごとに、代表的な場合で検証します。技術的な異常（ヘッダーの未指定、登録されていない社員、識別子の形式の誤り）も、ここで検証します（D-089）。

## 3. シナリオの書式

.feature は、次の書式で記述します（D-081）。

- 先頭に `# language: ja` を宣言します。
- 続くコメントに、テストの対象のクラス、検証の方針、規則の出典（要件定義の受け入れ基準と、設計の文書）、前提で作成する値の既定、シナリオにしない事柄とその理由を記述します。
- 業務処理のメソッドごとに、メソッドとの対応を示す区切りのコメントを置きます。

  ```
  # ── submit（申請する）の単体テストシナリオ ──
  # ── approve（POST /api/expense-claims/{id}/approval、経費申請を承認する）の結合テストシナリオ ──
  ```

- 機能には、単体テストは `@unit`、結合テストは `@integration` のタグを付けます。
- インタラクターとコントローラのシナリオには、対応するフローの番号のタグ（`@REQ-1-B` など）を付けます。ドメイン層の単体テストのシナリオには付けません。フローとシナリオの対応は、要件定義「7. フローとシナリオの対応」に記述します。
- シナリオの名前は、条件と結果を読点で区切った形とします。

  | 形 | 例 |
  |---|---|
  | 〜の場合、〜になる | 操作する社員が申請者の上長の場合、役割は上長になる |
  | 〜すると、〜になる | 次の承認者が承認すると、承認ルートの次の承認者の承認待ちになる |
  | 〜の〜は、受け付けない | 申請者でない社員の再申請は、受け付けない |

- 観測できる振る舞いだけを記述し、画面の操作手順や内部の処理は記述しません。ただし、ドメイン層の単体テストのシナリオでは、協調するクラスをテストダブルに替えるため、協調するクラスの結果を前提として記述できます。

## 4. シナリオを作成する対象

シナリオを作成する対象は、次のクラスとします（D-082）。

- 業務処理を持つクラス（経費申請、承認ルート、ドメインサービス、リポジトリの実装、インタラクター、コントローラ）
- 要件定義が定める値を保持するクラス（通知する文面を保持する `RejectionReason`）

次のクラスは、対象としません。これらの振る舞いは、使用する側のクラスのシナリオを通して検証されます。

- 値を保持するだけのクラス（`Money`、`EmployeeId`、`ExpenseClaimId`、`Employee`、`ExpenseClaimSnapshot`、Command、`ExpenseClaimResult`、`ClaimContentValues`、列挙など）
- 対応する用語のない部品（インタラクターの共通の部品、JPA 用のクラス、インフラストラクチャ層、アプリケーション層、プレゼンテーション層の Adapter、ドメイン層の Factory、要求と応答の本文、`ApiExceptionHandler` など）

受け入れ基準の「文面を通知する」（REQ-1-E1 から REQ-1-E4）は、`RejectionReason.feature` で検証します（D-088）。

## 5. ステップ定義

### 共通ステップと状態の共有

| 範囲 | 共通ステップ | 共有する状態 | 状態の共有の仕組み |
|---|---|---|---|
| 単体テスト | `steps.unit` の `CommonSteps` | `steps.unit` の `ScenarioContext` | PicoContainer。シナリオごとに作成し、ステップ定義のコンストラクタに注入する |
| インタラクターの結合テスト | `application.interactor` の `InteractorCommonSteps` | `application.interactor` の `InteractorScenarioContext` | Spring のシナリオスコープ（`@ScenarioScope`） |

- 結合テストのステップ定義は、`steps.unit` のクラスを参照しません。
- 前提の経費申請を作成するステップは、`InteractorCommonSteps` と `ExpenseClaimControllerTestSteps` の両方にあります。Spring の起動の範囲（`@DataJpaTest` と `@SpringBootTest`）が異なり、共有できないため、それぞれに置きます（D-087）。
- ステップ定義には、業務の規則を記述しません。テストの対象の呼び出しと、結果の検証だけを行います。
- シナリオに記述のない項目（発生日、摘要、領収書の有無）には、申請が受け付けられる値を与えます。
- メソッド名は、対訳表の「ステップ定義」に従います。同じステップ文には、同じメソッド名を使用します。

### ステップの値の変換

ステップの値の変換は、`steps.common` にまとめ、単体テストと結合テストのステップ定義から同じ方法で使用します（D-083）。

| クラス | 役割 |
|---|---|
| `ParameterTypes` | ステップ文のパラメータ型（{日付}、{金額}、{種別}、{状態} など）。すべてのテストドライバの glue に `steps.common` を加えて読み込む。変換は `StepValueConverter` に任せる。 |
| `StepValueConverter` | ステップ文と表の値（日付、金額、種別、役割、状態、承認ルート、承認の記録、領収書の有無、受け付けない理由）を、ドメインの値に変換する。`static` のメソッドだけを持つ。形式の誤りと不明な値は `IllegalArgumentException` とする。日本語の名称と列挙の値の対応は、対訳表の「列挙の値」に従う。 |
| `TestClock` | シナリオの中で今日の日付を設定できる時計。インタラクターとコントローラの結合テストで、アプリケーションの時計に代えて使用する。 |

## 6. JUnit のテスト

シナリオで扱わない次の検証は、JUnit のテストで行います（D-084）。

| 検証 | テスト | シナリオにしない理由 |
|---|---|---|
| 例外の変換 | `JpaExpenseClaimRepositoryExceptionTest`、`JpaEmployeeRepositoryExceptionTest`、`OperatorRoleFinderTest` | データベースへのアクセスの失敗やデータの不整合は、業務の振る舞いではなく、シナリオの前提として作成できない。 |
| 500 の応答 | `ApiExceptionHandlerTest` | 発生させるには、例外を差し込む必要がある。業務の振る舞いではない。 |
| OpenAPI の仕様 | `OpenApiDocumentationTest` | 生成された仕様の内容の検証であり、業務の振る舞いではない。 |
| 層の依存 | `LayerDependencyTest` | ソースコードの構造の検証であり、業務の振る舞いではない。 |
| 列挙の値の一致 | `ValueEnumConsistencyTest` | プレゼンテーション層の列挙（種別、状態、役割）の値が、ドメイン層の列挙の値と、名前と順序ともに一致することの検証であり、業務の振る舞いではない（D-096）。 |

## 7. 新しいシナリオを作成した際の確認

新しいシナリオを作成した際は、対象の処理に一時的に誤りを入れて、対応するシナリオが失敗することを確かめます。確かめた後は、誤りを取り除きます（D-090）。

## 8. リファクタリングの前の構成

リファクタリングの前は、関心事ごとの .feature（`features/` の直下の6つ）を、ドメイン層と申請 API の両方に対して、2つの起動クラスで実行していました。この構成の .feature、起動クラス、ステップ定義は削除しました。サーバーを起動して HTTP で要求を送信する検証は、残していません（D-085）。
