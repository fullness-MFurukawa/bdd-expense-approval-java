# bdd-expense-approval

経費精算の承認業務を題材に、Gherkin で記述した仕様（`.feature`）を実行するサンプルの Java 版です。

## 構成

| ディレクトリ・ファイル | 内容 |
|---|---|
| `docs/requirements/regulation.md` | 経費精算規程（業務担当者が作成した原文） |
| `docs/requirements/requirements.md` | 要件定義（ユースケース記述と受け入れ基準） |
| `docs/requirements/images/` | ユースケース図などの画像 |
| `docs/design/architecture.md` | アーキテクチャ（層構成、依存の向き） |
| `docs/design/domain.md` | ドメイン層の設計 |
| `docs/design/application.md` | アプリケーション層の設計 |
| `docs/design/infrastructure.md` | インフラストラクチャ層の設計（永続化） |
| `docs/design/presentation.md` | プレゼンテーション層の設計（申請 API） |
| `docs/design/testing.md` | テストの設計（テストの構成、層ごとのテストの水準、シナリオの書式） |
| `docs/design/decisions.md` | 設計判断の記録 |
| `docs/design/images/` | アーキテクチャ図、クラス図などの画像 |
| `docs/shared/ubiquitous-language.md` | ユビキタス言語（業務担当者と開発者が共有する用語と、その意味） |
| `docs/shared/glossary.md` | 対訳表（要件定義の用語と、設計の実装名を対応づける） |
| `docs/work/tasks.md` | 実装タスク |
| `features/` | .feature（`src/main` のパッケージに揃えた層ごとのフォルダに配置する） |
| `.github/workflows/` | GitHub Actions のワークフロー |
| `CLAUDE.md` | 規約ファイル |
| `build.gradle`、`src/` | Spring Boot のプロジェクト（Java + Cucumber-JVM） |

## 設計原則とデザインパターン

このプロジェクトで使用している設計原則、アーキテクチャ、ドメイン駆動設計の構成要素と、適用している箇所を示します。パッケージ名は、`jp.co.fullness.expense` からの相対で示します。設計判断の内容と理由は、`docs/design/decisions.md` の各番号を参照してください。

![アーキテクチャ図](docs/design/images/architecture.png)

### 設計原則

| 設計原則 | 適用している箇所 | 内容 | 設計判断 |
|---|---|---|---|
| 単一責任の原則 | `domain.service` の `ApprovalRoutePolicy`、`SubmissionPolicy` | 承認ルートの決定と申請の検証を、経費申請から分離する。 | D-004 |
| | `infrastructure.adapter` の `ExpenseClaimEntityAdapter`、`EmployeeEntityAdapter` | モデルの変換を、JPA 用のクラスから分離する。JPA 用のクラス（`infrastructure.entity`）は、値の保持だけを担当する。 | D-093 |
| | `application.adapter` の `ClaimContentAdapter`、`ExpenseClaimResultAdapter` | モデルの変換を、インタラクターから分離する。インタラクターは、ユースケースの実行の手順だけを担当する。 | D-095 |
| | `presentation.adapter` の `ClaimContentRequestAdapter`、`ExpenseClaimResponseAdapter` | モデルの変換を、要求と応答のクラスから分離する。要求と応答のクラス（`presentation.request`、`presentation.response`）は、値の保持だけを担当する。 | D-096 |
| | `domain.factory` の `Factory`、`domain.model` の `ExpenseClaimFactoryImpl` | 値からの集約の組み立て（復元）を、`ExpenseClaim` から分離する。新しい経費申請の作成は、`ExpenseClaim` の申請する処理が担当する。`ExpenseClaim` が公開する処理は、業務処理だけとする。 | D-094 |
| 依存関係逆転の原則 | `domain.repository` の `ExpenseClaimRepository`、`EmployeeRepository` と、`infrastructure.repository` の実装 | リポジトリのインターフェイスをドメイン層に置き、インフラストラクチャ層が実装する。ドメイン層は、永続化の方法に依存しない。 | D-046 |
| | `application.usecase` のユースケースのインターフェイスと、`application.interactor` のインタラクター | プレゼンテーション層は、インタラクターではなく、ユースケースのインターフェイスに依存する。 | D-069、D-071 |
| インターフェイス分離の原則 | `application.usecase` の `SubmitExpenseClaimUseCase` など7つのインターフェイス | 1つのユースケースに1つのインターフェイスを対応させ、処理は `execute` の1つだけとする。利用する側は、必要なユースケースのインターフェイスだけに依存できる。 | D-070 |
| | `shared.adapter` の `Adapter`、`BidirectionalAdapter` | 変換だけのインターフェイス（`Adapter`）と、復元を加えたインターフェイス（`BidirectionalAdapter`）を分ける。 | D-093 |

### アーキテクチャ

| 項目 | 適用している箇所 | 内容 | 設計判断 |
|---|---|---|---|
| クリーンアーキテクチャの層構成 | `domain`、`application`、`infrastructure`、`presentation` | 依存の向きを内側（ドメイン層）に向ける。ドメイン層は、Java の標準ライブラリとドメイン層自身だけに依存し、Spring と JPA に依存しない。プレゼンテーション層は、ドメイン層のうち例外だけを参照し、要求と応答の本文にはプレゼンテーション層の列挙を使用する。 | D-055、D-068、D-096 |
| ユースケースとインタラクター | `application.usecase`、`application.interactor` | 『Clean Architecture』の用語に揃え、ユースケースのインターフェイスと、その実装であるインタラクターに分ける。 | D-069、D-070 |
| Command と Result | `application.command`、`application.result` | ユースケースは、入力（Command）を受け取り、出力（Result）を返す。項目は標準の型とし、ドメイン層の型を使用しない。 | D-095 |
| フレームワークからの独立 | `domain.service` の `@DomainService`、`domain.factory` の `@DomainFactory`、`config` の `DomainServiceConfiguration`、`DomainFactoryConfiguration` | ドメイン層で定義した、Spring に依存しないアノテーションを付け、Spring への登録はドメイン層の外の設定で行う。 | D-045、D-094 |
| | `shared.exception` の `InternalException` | データベースへのアクセスの例外を、フレームワークに依存しない例外に変換する。上位の層は、Spring や JPA の例外の型に依存しない。 | D-072、D-075 |
| 層に属さない共通のパッケージ | `shared` | 複数の層で使用するクラスを置く。Java の標準ライブラリと `shared` 自身だけに依存する。ドメイン層は `shared` を参照しない。 | D-075、D-093 |
| Adapter | `shared.adapter`（インターフェイス）、`presentation.adapter`、`application.adapter`、`infrastructure.adapter`（実装） | 層をまたぐモデルの変換を担当する。各層の Adapter は、その層の `adapter` パッケージに置く。 | D-093、D-095、D-096 |

このプロジェクトの Adapter は、「モデルの変換を担当するクラス」を指します。インターフェイスの合わないクラスを既存のインターフェイスに合わせる、GoF の Adapter パターンとは異なります。

層の依存は、ArchUnit を使用したテスト `LayerDependencyTest` で検証しています（D-068）。規則は12個で、ドメイン層が他の層や Spring、JPA に依存しないこと、プレゼンテーション層が、インタラクターとアプリケーション層の Adapter に依存しないこと、ドメイン層については例外だけを参照すること、Adapter の実装を `adapter` パッケージに置くこと、`ExpenseClaim` のコンストラクタを呼び出すのは `ExpenseClaim` と `ExpenseClaimFactoryImpl` だけであることなどを含みます（D-074、D-075、D-093、D-094、D-096）。規則の一覧は、`docs/design/architecture.md`「層の依存の検証」に示します。

### ドメイン駆動設計の構成要素

| 構成要素 | 適用している箇所 | 内容 | 設計判断 |
|---|---|---|---|
| エンティティ | `domain.model` の `ExpenseClaim`、`Employee` | 識別子（`ExpenseClaimId`、`EmployeeId`）で区別する。 | D-043、D-047 |
| 値オブジェクト | `domain.model` の `Money`、`EmployeeId`、`ExpenseClaimId`、`ApprovalRoute`、列挙（`ExpenseType`、`ClaimStatus`、`ApproverRole`、`RejectionReason`） | 値で区別し、`record` または列挙とする。`RejectionReason` は、通知する文面を保持する。 | D-006、D-009、D-047 |
| 集約 | `domain.model` の `ExpenseClaim`（集約ルート） | 申請の内容、状態、承認ルート、承認の記録をまとめる。状態の遷移は、経費申請の処理だけが行う。経費申請の生成は、申請する処理（`submit`）と、Factory による復元に限る。 | D-010、D-094 |
| ドメインサービス | `domain.service` の `ApprovalRoutePolicy`、`SubmissionPolicy`、`ApproverRoleResolver` | 経費申請に属さない業務の判断（承認ルートの決定、申請の検証、役割の判定）を担当する。`@DomainService` を付ける。 | D-004、D-044、D-045 |
| リポジトリ | `domain.repository` の `ExpenseClaimRepository`、`EmployeeRepository` | 経費申請と社員を、保存する、識別子で取得する。実装はインフラストラクチャ層に置く。 | D-046 |
| Factory | `domain.factory` の `Factory`、`domain.model` の `ExpenseClaimFactoryImpl`、`ExpenseClaimSnapshot` | 組み立ての元になる値（`ExpenseClaimSnapshot`）から、経費申請の集約を組み立てる。検証と承認ルートの決定は行わない。 | D-094 |

## 範囲に含めない事項

このサンプルは、認証を範囲に含めません。申請 API では、操作する社員の識別子を要求のヘッダー `X-Employee-Id` で指定します。実際のシステムでは、認証によって操作する社員を特定する必要があります。

また、参照できる範囲を制限しません。どの社員も、すべての経費申請を参照できます。

## 実行方法

Java 21 が必要です。コマンドは、プロジェクトの直下で実行します（Windows では `gradlew.bat` を使用します）。

### テストを実行する

すべてのテスト（ドメイン層の単体テスト、リポジトリの実装、インタラクター、コントローラの結合テストのシナリオと、JUnit のテスト）を実行します。

```bash
./gradlew cleanTest test
```

`cleanTest` は、前回の結果を消して、テストを必ず実行し直すために指定します。結果は `build/reports/tests/test/index.html` で確認できます。

テストドライバは、テストの対象のクラスと同じパッケージに、`<対象のクラス>Test` の名前で置いています（`docs/design/testing.md`）。一部だけを実行する場合は、テストドライバまたはパッケージを `--tests` で指定します。

```bash
# 1つのクラスのシナリオだけ（ExpenseClaim の単体テスト）
./gradlew cleanTest test --tests jp.co.fullness.expense.domain.model.ExpenseClaimTest

# ドメイン層の単体テストだけ
./gradlew cleanTest test --tests "jp.co.fullness.expense.domain.*"

# インタラクターのテストだけ（結合テストのシナリオと、OperatorRoleFinderTest）
./gradlew cleanTest test --tests "jp.co.fullness.expense.application.interactor.*"

# 層の依存の検証だけ
./gradlew cleanTest test --tests jp.co.fullness.expense.LayerDependencyTest
```

`--tests` には、クラスの完全修飾名（`jp.co.fullness.expense.LayerDependencyTest`）か、単純名（`LayerDependencyTest`）を指定します。パッケージの前方一致（`jp.co.fullness.expense.infrastructure.*`）も使用できます。

`*` で始まる指定（`"*LayerDependencyTest"` など）は使用しないでください。指定したテストは成功しますが、指定に一致しない Cucumber のテストドライバ（`ExpenseClaimTest`、`SubmitExpenseClaimInteractorTest` など）が、`initializationError`（`NoTestsDiscoveredException`）で失敗します。`*` で始まる指定では、Gradle がクラスの段階でテストドライバを除けず、シナリオだけを取り除くため、テストドライバのシナリオが0件になるからです。テストドライバは、シナリオが0件の場合に失敗する設定のままとしています（D-073）。

### GitHub Actions でテストを実行する

`master` ブランチへのプッシュと、プルリクエストを契機に、GitHub Actions のワークフロー（`.github/workflows/test.yml`）が実行されます。ワークフローは、Java 21 を設定し、`./gradlew test` ですべてのテストを実行して、テストの報告書を保存します（D-100）。

結果は、GitHub のリポジトリの「Actions」タブで、ワークフロー「テスト」の実行を開いて確認できます。テストの報告書は、実行のページの「Artifacts」に `test-report` の名前で保存されます。ダウンロードして展開し、`index.html` を開くと、テストごとの結果を確認できます。報告書は、テストが失敗した場合も保存されます。

### アプリケーションを起動する

```bash
./gradlew bootRun
```

`http://localhost:8080` で申請 API が起動します。データベースはメモリ上の H2 であり、停止すると内容は消えます。停止するには、Ctrl+C を押します。

起動の際に、次のサンプルの社員が登録されます。

| 社員の識別子 | 役割 |
|---|---|
| `E001` | 申請者（上長は `E002`、部門長は `E003`） |
| `E002` | 上長 |
| `E003` | 部門長 |
| `E004` | 経理部門の担当者 |

### 申請と参照の例

社員 `E001` で、今日の日付を発生日として、10,000円の交通費を申請します。操作する社員は、ヘッダー `X-Employee-Id` で指定します。

発生日には、日本時間での今日以前の日付を指定してください。アプリケーションは日本時間で今日の日付を判定するため、`$(date +%F)` が日本時間より先の日付を返す環境では、申請を受け付けません。

```bash
curl -i -X POST http://localhost:8080/api/expense-claims \
  -H "Content-Type: application/json" \
  -H "X-Employee-Id: E001" \
  -d "{\"type\":\"TRANSPORTATION\",\"amount\":10000,\"incurredOn\":\"$(date +%F)\",\"description\":\"業務のための経費\",\"receiptAttached\":true}"
```

申請を受け付けると、`201` と、経費申請を参照する URL（`Location` ヘッダー）が返ります。

```
HTTP/1.1 201
Location: /api/expense-claims/9e49a84f-bfc2-456b-b798-ccc8b9e85e3b

{"id":"9e49a84f-bfc2-456b-b798-ccc8b9e85e3b","applicantId":"E001","type":"TRANSPORTATION","amount":10000,"incurredOn":"2026-12-14","description":"業務のための経費","receiptAttached":true,"status":"PENDING_APPROVAL","approvalRoute":["SUPERVISOR"],"nextApprover":"SUPERVISOR"}
```

返された識別子を指定して、経費申請を参照します。

```bash
curl http://localhost:8080/api/expense-claims/9e49a84f-bfc2-456b-b798-ccc8b9e85e3b
```

続けて、上長（`E002`）が承認する場合は、次のように実行します。

```bash
curl -X POST http://localhost:8080/api/expense-claims/9e49a84f-bfc2-456b-b798-ccc8b9e85e3b/approval \
  -H "X-Employee-Id: E002"
```

識別子は、申請のたびに異なります。API の一覧と、失敗の応答は、`docs/design/presentation.md` を参照してください。

### Swagger UI から操作する

アプリケーションを起動した後、ブラウザで次の URL を開きます。

- Swagger UI：`http://localhost:8080/swagger-ui.html`（`/swagger-ui/index.html` に転送されます）
- 申請 API の仕様（OpenAPI、JSON）：`http://localhost:8080/v3/api-docs`

Swagger UI には、申請 API の7つの操作（経費を申請する、経費申請を承認する、差し戻す、修正して再申請する、参照する、取り下げる、精算する）が、説明と応答とともに表示されます。操作を開いて「Try it out」を押し、値を入力して「Execute」を押すと、申請 API を呼び出せます。操作する社員の識別子は、`X-Employee-Id` の欄に入力します。

Swagger UI と仕様は、常に有効にしています。これは、このプロジェクトが学習用のサンプルであり、本番の環境を持たないためです。実際のシステムでは、仕様と Swagger UI の公開の範囲を制限する必要があります（たとえば、開発の環境だけで有効にする、利用者を認証で制限する）。

#### 手順1：上長だけが承認する経費（3,000円の交通費）

1. 「経費を申請する」で、`X-Employee-Id` に `E001` を入力し、要求の本文に次の内容を入力して実行します。`incurredOn` には、日本時間での今日の日付を入力します。

   ```json
   {"type":"TRANSPORTATION","amount":3000,"incurredOn":"<今日の日付（yyyy-MM-dd）>","description":"顧客訪問の交通費","receiptAttached":true}
   ```

   `201` が返り、`status` は `PENDING_APPROVAL`、`approvalRoute` は `["SUPERVISOR"]` です。応答の `id` を控えます。
2. 「経費申請を承認する」で、`X-Employee-Id` に `E002`（上長）、`id` に控えた識別子を入力して実行します。`status` は `APPROVED` になります。
3. 「経費申請を精算する」で、`X-Employee-Id` に `E004`（経理部門の担当者）を入力して実行します。`status` は `SETTLED` になります。
4. 「経費申請を参照する」で、`id` を入力して実行すると、経費申請の内容と状態を確認できます。

#### 手順2：部門長と経理が加わる経費（150,000円の備品）

1. 「経費を申請する」で、`X-Employee-Id` に `E001` を入力し、次の内容で申請します。`approvalRoute` は `["SUPERVISOR","DEPARTMENT_HEAD","ACCOUNTING"]` になります。

   ```json
   {"type":"EQUIPMENT","amount":150000,"incurredOn":"<今日の日付（yyyy-MM-dd）>","description":"業務用の備品","receiptAttached":true}
   ```

2. 「経費申請を承認する」を、`E002`（上長）、`E003`（部門長）、`E004`（経理部門の担当者）の順に実行します。最後の承認で、`status` は `APPROVED` になります。順序を誤ると、`409`（操作を受け付けない）が返ります。
3. 「経費申請を精算する」を `E004` で実行します。`status` は `SETTLED` になります。

差戻しと再申請を試す場合は、承認の前に「経費申請を差し戻す」を `E002` で実行し、「経費申請を修正して再申請する」を `E001` で実行します。「経費申請を取り下げる」は、承認待ちまたは差戻しの状態のときに、`E001` で実行できます。
