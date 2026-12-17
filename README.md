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
| `CLAUDE.md` | 規約ファイル |
| `build.gradle`、`src/` | Spring Boot のプロジェクト（Java + Cucumber-JVM） |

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
