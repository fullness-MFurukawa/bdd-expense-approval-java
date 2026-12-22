# プロジェクトの指示

書籍『実践 振る舞い駆動開発』のサンプルプロジェクトです。経費精算の承認業務を題材に、Gherkin で記述した仕様（`.feature`）を Java で実行します。

この文書は、段階6（申請 API）に加えて、段階8（継続的な検証）のワークフローの追加（D-100）までを反映した版です。段階が進むごとに、必要な方針を追加します。

## 守るべき事項

### 日本語で対話する

質問、報告、文書は、すべて日本語で記述してください。

### 表記を統一する

interface の日本語の表記は「インターフェイス」とします。文書、Javadoc、コメントに適用します。

### 推測で補わない

`docs/requirements/regulation.md` と `docs/requirements/requirements.md` に記述されていない値や文言を、推測で補わないでください。判断が必要な箇所に達した場合は、作業を進める前に質問してください。

対象となるのは、金額や日数などの数値、エラーメッセージの文面、境界値の扱い、条件が競合した場合の優先順位、規程に記載のない手続きです。いずれも業務上の判断であり、開発側で定めてよいものではありません。

### 仕様を変更しない

`features/` の配下の .feature と `docs/requirements/` の文書は、指示がない限り変更しないでください。シナリオが失敗する場合は、実装を修正してください。仕様の変更が必要と判断した場合は、変更する前に質問してください。

### 文書の役割

| 文書 | 役割 |
|---|---|
| `docs/requirements/regulation.md` | 経費精算規程。業務担当者が作成した原文。変更しない。 |
| `docs/requirements/requirements.md` | 要件定義。ユースケース記述（流れと分岐の構造）と、受け入れ基準（具体的な値で定めた規則）で記述する。 |
| `features/<層>/<種類>/*.feature` | 実行可能な仕様。テストの対象のクラスごとに1つ作成し、`src/main` のパッケージに揃えた層ごとのフォルダ（`features/domain/model/ExpenseClaim.feature` など）に配置する。インタラクターとコントローラのシナリオには、対応するフローの番号のタグ（`@REQ-1-A1` など）を付ける。 |
| `docs/shared/ubiquitous-language.md` | ユビキタス言語。業務担当者と開発者が共有する用語と、その意味を定める。実装言語に依存しない。 |
| `docs/shared/glossary.md` | 対訳表。ユビキタス言語の用語と、クラス名、属性名、メソッド名、列挙の値の対応を定める。 |
| `docs/design/architecture.md` | アーキテクチャ。層構成、依存の向き、パッケージ構成を定める。 |
| `docs/design/domain.md` | ドメイン層の設計。ドメインモデル、状態遷移、業務上の失敗の表現を定める。 |
| `docs/design/application.md` | アプリケーション層の設計。ユースケースの実行の手順を定める。 |
| `docs/design/infrastructure.md` | インフラストラクチャ層の設計。永続化を定める。 |
| `docs/design/presentation.md` | プレゼンテーション層の設計。申請 API の入出力と、失敗の応答を定める。 |
| `docs/design/testing.md` | テストの設計。テストの構成、層ごとのテストの水準、シナリオの書式、ステップ定義の構成を定める。 |
| `docs/design/decisions.md` | 設計判断の記録。判断と、その理由を記録する。 |
| `docs/work/tasks.md` | 実装タスク。作業はこの文書のタスクを単位として進める。 |

### .feature の記述

- 先頭に `# language: ja` を宣言し、日本語キーワード（機能、背景、シナリオ、シナリオアウトライン、例、前提、もし、ならば、かつ）で記述する。
- 1つのシナリオで1つの振る舞いを扱う。
- 観測できる振る舞いだけを記述する。画面の操作手順や内部の処理は記述しない。ただし、ドメイン層の単体テストのシナリオでは、協調するクラスをテストダブルに替えるため、協調するクラスの結果を前提として記述できる。
- 具体的な値を使用する。
- 先頭のコメントに、テストの対象のクラス、検証の方針、規則の出典を記述する。業務処理のメソッドごとに、メソッドとの対応を示す区切りのコメント（`# ── submit（申請する）の単体テストシナリオ ──` など）を置く。
- 機能に `@unit`（単体テスト）または `@integration`（結合テスト）のタグを付ける。インタラクターとコントローラのシナリオには、対応するフローの番号のタグを付ける。
- シナリオの名前は、条件と結果を読点で区切った形（「〜の場合、〜になる」「〜すると、〜になる」「〜の〜は、受け付けない」）とする。

## 設計の方針

設計の判断は開発者が行います。設計の文書に記述されていない判断が必要になった場合や、設計の変更が必要と判断した場合は、作業を進める前に質問してください。

### 層構成

- 層構成、依存の向き、パッケージ構成は、`docs/design/architecture.md` に従う。
- ドメイン層（`jp.co.fullness.expense.domain`）は、Spring と JPA に依存させない。ドメイン層で使用できるのは、Java の標準ライブラリだけである。
- ドメインモデルは、`docs/design/domain.md` に従う。アプリケーション層、インフラストラクチャ層、プレゼンテーション層は、それぞれ `application.md`、`infrastructure.md`、`presentation.md` に従う。
- アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定（`jp.co.fullness.expense.config`）では、Spring のアノテーションを使用する。
- ドメインサービスには、ドメイン層の `@DomainService` を付ける。Spring への登録は、設定の `DomainServiceConfiguration` が行う。
- Factory の実装には、ドメイン層の `@DomainFactory` を付ける。Spring への登録は、設定の `DomainFactoryConfiguration` が行う。経費申請の復元は、Factory を通す方法だけとする。
- アプリケーション層は、ユースケースのインターフェイス（`application.usecase`）と、その実装であるインタラクター（`application.interactor`）に分ける。プレゼンテーション層は、アプリケーション層のうち `application.usecase`、`application.command`、`application.result`、`application.exception` を参照し、`application.interactor` を参照しない。ユースケースのインターフェイスは、Command を受け取り、Result を返す。Command と Result の項目は標準の型とし、ドメイン層の型を使用しない。
- プレゼンテーション層は、`application.adapter` を参照しない。ドメイン層のうち例外（`domain.exception`）だけを参照し、要求と応答の本文の種別、状態、役割には、プレゼンテーション層の列挙（`presentation.value`）を使用する。
- 1つのユースケースに、1つのインターフェイスと1つのインタラクターを対応させる。インターフェイスの処理は `execute` の1つだけとする。複数のインタラクターで共通の処理は、`application.interactor` の中の共通の部品とする。
- 各層のパッケージは、クラスの種類ごとに分ける（`docs/design/architecture.md`「2. パッケージ構成」）。
- Lombok は使用しない。
- OpenAPI のアノテーション（springdoc-openapi）は、プレゼンテーション層だけで使用する。申請 API の説明は、`presentation.controller` の `ExpenseClaimApi` に記述する。
- `jp.co.fullness.expense.shared` は、層ではなく、どの層にも属さない共通のパッケージである。Java の標準ライブラリと shared 自身だけに依存させる。ドメイン層は、shared を参照しない。システムの内部のエラー（`InternalException`）は、`shared.exception` に置く。変換のインターフェイス（`Adapter`、`BidirectionalAdapter`）は、`shared.adapter` に置き、各層の Adapter はその層の `adapter` パッケージに置く。
- 層の依存は、`LayerDependencyTest`（ArchUnit）で検証する。層の規則を変更した場合は、同じ作業の中で `LayerDependencyTest` も更新する。

### 単一責任の原則

- 1つのクラスは、1つの責務だけを持つ。
- 既存のクラスに、責務の異なる処理を加えない。責務の異なる処理が必要な場合は、クラスを分ける。
- 次の責務は、担当するクラスを定めている。
  - モデルの変換は、各層の Adapter が担当する。
  - 値からの集約の組み立て（復元）は、Factory が担当する。新しい経費申請の作成は、業務の操作であるため、`ExpenseClaim` の申請する処理が担当する。
  - 値の保持は、JPA 用のクラス、Command、Result、要求と応答の本文が担当する。これらのクラスには、変換の処理を持たせない。

### 命名

- クラス名、属性名、メソッド名、列挙の値は、対訳表（`docs/shared/glossary.md`）に従う。
- 対訳表に無い名前が必要になった場合は、名前を付ける前に質問する。
- 新しい用語が必要になった場合や、用語の意味を変更する必要が生じた場合は、追加または変更する前に質問する。

### 業務上の失敗

- 業務上の失敗は、`ClaimRejectedException` と `OperationNotAllowedException` の2種類の例外で表す。使い分けは、`docs/design/domain.md` の「3. 業務上の失敗と例外」に従う。
- 通知する文面は、`docs/requirements/requirements.md` の受け入れ基準に記述された文面と、一字一句一致させる。文面を追加または変更しない。
- この規則の対象は、業務上の失敗を通知する文面である。500 の応答の固定の文面は、業務上の失敗の通知ではなく、`docs/design/presentation.md`「4. 失敗の応答」で定める（D-097）。
- 失敗の HTTP の応答は、`docs/design/presentation.md` の「4. 失敗の応答」に従う。

### テストの構成

- テストの構成は、`docs/design/testing.md` に従う。
- テストの対象のクラス、.feature、テストドライバ、ステップ定義を1対1に対応させ、配置を `src/main` のパッケージに揃える。テストドライバは `<対象のクラス>Test`、ステップ定義は `<対象のクラス>TestSteps` とする。
- シナリオを作成する対象は、業務処理を持つクラスと、要件定義が定める値を保持するクラスとする。値を保持するだけのクラスと、対応する用語のない部品は対象としない。
- ドメイン層は単体テストとし、協調するクラスはテストダブルに替える。リポジトリの実装、インタラクター、コントローラは結合テストとする。各層の水準は、`docs/design/testing.md`「2. 層ごとのテストの水準」に従う。
- 例外の変換、500 の応答、OpenAPI の仕様、層の依存、プレゼンテーション層とドメイン層の列挙の値の一致は、JUnit のテストで検証する。
- 新しいシナリオを作成した際は、対象の処理に一時的に誤りを入れて、対応するシナリオが失敗することを確かめる。

### ステップ定義

- ステップ定義は、テストドライバと同じパッケージに配置する。メソッド名は、対訳表の「ステップ定義」に従い、同じステップ文には同じメソッド名を使用する。
- 単体テストの共通ステップは `jp.co.fullness.expense.steps.unit` の `CommonSteps` に、ステップ定義のクラスの間で共有する状態は `ScenarioContext` に置く。状態の共有には PicoContainer を使用する。
- インタラクターの結合テストの共通ステップは `InteractorCommonSteps` に、共有する状態は `InteractorScenarioContext`（Spring のシナリオスコープ）に置く。結合テストのステップ定義は、`steps.unit` のクラスを参照しない。
- パラメータ型は `jp.co.fullness.expense.steps.common` の `ParameterTypes` に置く。ステップ文と表の値（日付、金額、種別、状態、承認ルート、承認の記録など）の変換は、同じパッケージの `StepValueConverter` で行う。すべてのテストドライバの glue に `steps.common` を加える。
- ステップ定義には、業務の規則を記述しない。テストの対象の呼び出しと、結果の検証だけを行う。
- シナリオに記述のない項目（発生日、摘要、領収書の有無）には、申請が受け付けられる値を与える。

### 文書の更新

- 実装の中で、設計または名前の追加や変更が生じた場合は、同じ作業の中で、対訳表と設計の文書を更新する。
- 用語を追加または変更した場合は、同じ作業の中で、ユビキタス言語（`docs/shared/ubiquitous-language.md`）を更新する。
- 設計判断を追加した場合は、`docs/design/decisions.md` に記録する。

## ディレクトリ構成

```
docs/
├── requirements/         要件定義に分類される文書
│   ├── regulation.md     経費精算規程
│   ├── requirements.md   要件定義（ユースケース記述、受け入れ基準）
│   └── images/           ユースケース図などの画像
├── design/               設計に分類される文書
│   ├── architecture.md   アーキテクチャ
│   ├── domain.md         ドメイン層の設計
│   ├── application.md    アプリケーション層の設計
│   ├── infrastructure.md インフラストラクチャ層の設計
│   ├── presentation.md   プレゼンテーション層の設計
│   ├── testing.md        テストの設計
│   ├── decisions.md      設計判断の記録
│   └── images/           アーキテクチャ図、クラス図などの画像
├── shared/               要件定義と設計の両方で使用する文書
│   ├── ubiquitous-language.md  ユビキタス言語
│   └── glossary.md       対訳表
└── work/                 作業の進め方と記録に関する文書
    └── tasks.md          実装タスク
features/                 .feature（src/main のパッケージに揃える）
├── domain/               ドメイン層の単体テスト
├── application/          インタラクターの結合テスト
├── infrastructure/       リポジトリの実装の結合テスト
└── presentation/         コントローラの結合テスト
src/main/java/            実装
src/test/java/            テストドライバ、ステップ定義、JUnit のテスト
.github/workflows/        GitHub Actions のワークフロー
```
