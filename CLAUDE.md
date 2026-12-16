# プロジェクトの指示

書籍『実践 振る舞い駆動開発』のサンプルプロジェクトです。経費精算の承認業務を題材に、Gherkin で記述した仕様（`.feature`）を Java で実行します。

この文書は、段階6（申請 API）の時点の版です。段階が進むごとに、必要な方針を追加します。

## 守るべき事項

### 日本語で対話する

質問、報告、文書は、すべて日本語で記述してください。

### 推測で補わない

`docs/requirements/regulation.md` と `docs/requirements/requirements.md` に記述されていない値や文言を、推測で補わないでください。判断が必要な箇所に達した場合は、作業を進める前に質問してください。

対象となるのは、金額や日数などの数値、エラーメッセージの文面、境界値の扱い、条件が競合した場合の優先順位、規程に記載のない手続きです。いずれも業務上の判断であり、開発側で定めてよいものではありません。

### 仕様を変更しない

`features/*.feature` と `docs/requirements/` の文書は、指示がない限り変更しないでください。シナリオが失敗する場合は、実装を修正してください。仕様の変更が必要と判断した場合は、変更する前に質問してください。

### 文書の役割

| 文書 | 役割 |
|---|---|
| `docs/requirements/regulation.md` | 経費精算規程。業務担当者が作成した原文。変更しない。 |
| `docs/requirements/requirements.md` | 要件定義。ユースケース記述（流れと分岐の構造）と、受け入れ基準（具体的な値で定めた規則）で記述する。 |
| `features/*.feature` | 実行可能な仕様。ユースケース記述のフローから導き、受け入れ基準を具体的な実例で示したシナリオ。対応するフローの番号のタグ（`@REQ-1-A1` など）を付ける。 |
| `docs/shared/ubiquitous-language.md` | ユビキタス言語。業務担当者と開発者が共有する用語と、その意味を定める。実装言語に依存しない。 |
| `docs/shared/glossary.md` | 対訳表。ユビキタス言語の用語と、クラス名、属性名、メソッド名、列挙の値の対応を定める。 |
| `docs/design/architecture.md` | アーキテクチャ。層構成、依存の向き、パッケージ構成を定める。 |
| `docs/design/domain.md` | ドメイン層の設計。ドメインモデル、状態遷移、業務上の失敗の表現を定める。 |
| `docs/design/application.md` | アプリケーション層の設計。ユースケースの実行の手順を定める。 |
| `docs/design/infrastructure.md` | インフラストラクチャ層の設計。永続化を定める。 |
| `docs/design/presentation.md` | プレゼンテーション層の設計。申請 API の入出力と、失敗の応答を定める。 |
| `docs/design/decisions.md` | 設計判断の記録。判断と、その理由を記録する。 |
| `docs/work/tasks.md` | 実装タスク。作業はこの文書のタスクを単位として進める。 |

### .feature の記述

- 先頭に `# language: ja` を宣言し、日本語キーワード（機能、背景、シナリオ、シナリオアウトライン、例、前提、もし、ならば、かつ）で記述する。
- 1つのシナリオで1つの振る舞いを扱う。
- 観測できる振る舞いだけを記述する。画面の操作手順や内部の処理は記述しない。
- 具体的な値を使用する。

## 設計の方針

設計の判断は開発者が行います。設計の文書に記述されていない判断が必要になった場合や、設計の変更が必要と判断した場合は、作業を進める前に質問してください。

### 層構成

- 層構成、依存の向き、パッケージ構成は、`docs/design/architecture.md` に従う。
- ドメイン層（`jp.co.fullness.expense.domain`）は、Spring と JPA に依存させない。ドメイン層で使用できるのは、Java の標準ライブラリだけである。
- ドメインモデルは、`docs/design/domain.md` に従う。アプリケーション層、インフラストラクチャ層、プレゼンテーション層は、それぞれ `application.md`、`infrastructure.md`、`presentation.md` に従う。
- アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定（`jp.co.fullness.expense.config`）では、Spring のアノテーションを使用する。
- ドメインサービスには、ドメイン層の `@DomainService` を付ける。Spring への登録は、設定の `DomainServiceConfiguration` が行う。
- アプリケーション層は、ユースケースのインターフェース（`application.usecase`）と、その実装であるインタラクター（`application.interactor`）に分ける。プレゼンテーション層は、アプリケーション層のうち `application.usecase` と `application.exception` を参照し、`application.interactor` を参照しない。
- 1つのユースケースに、1つのインターフェースと1つのインタラクターを対応させる。インターフェースの処理は `execute` の1つだけとする。複数のインタラクターで共通の処理は、`application.interactor` の中の共通の部品とする。
- 各層のパッケージは、クラスの種類ごとに分ける（`docs/design/architecture.md`「2. パッケージ構成」）。
- Lombok は使用しない。
- OpenAPI のアノテーション（springdoc-openapi）は、プレゼンテーション層だけで使用する。申請 API の説明は、`presentation.controller` の `ExpenseClaimApi` に記述する。
- `jp.co.fullness.expense.shared` は、層ではなく、どの層にも属さない共通のパッケージである。Java の標準ライブラリと shared 自身だけに依存させる。ドメイン層は、shared を参照しない。システムの内部のエラー（`InternalException`）は、`shared.exception` に置く。
- 層の依存は、`LayerDependencyTest`（ArchUnit）で検証する。層の規則を変更した場合は、同じ作業の中で `LayerDependencyTest` も更新する。

### 命名

- クラス名、属性名、メソッド名、列挙の値は、対訳表（`docs/shared/glossary.md`）に従う。
- 対訳表に無い名前が必要になった場合は、名前を付ける前に質問する。
- 新しい用語が必要になった場合や、用語の意味を変更する必要が生じた場合は、追加または変更する前に質問する。

### 業務上の失敗

- 業務上の失敗は、`ClaimRejectedException` と `OperationNotAllowedException` の2種類の例外で表す。使い分けは、`docs/design/domain.md` の「3. 業務上の失敗と例外」に従う。
- 通知する文面は、`docs/requirements/requirements.md` の受け入れ基準に記述された文面と、一字一句一致させる。文面を追加または変更しない。
- 失敗の HTTP の応答は、`docs/design/presentation.md` の「4. 失敗の応答」に従う。

### ステップ定義

- ドメイン層に対するステップ定義は `jp.co.fullness.expense.steps.domain` に、申請 API に対するステップ定義は `jp.co.fullness.expense.steps.api` に配置する。パラメータ型は `jp.co.fullness.expense.steps.common` に配置する。メソッド名は、対訳表の「ステップ定義」に従い、同じステップ文には同じメソッド名を使用する。
- 社員の区別が必要なシナリオには `@api` のタグを付け、申請 API に対してだけ実行する。`DomainCucumberTest` では、このタグを除外する。
- ステップ定義には、業務の規則を記述しない。ドメイン層の呼び出しと、結果の検証だけを行う。
- シナリオに記述のない項目（発生日、摘要、領収書の有無）には、申請が受け付けられる値を与える。
- 日付（「2027年9月15日」）と金額（「10,000円」）の変換は、ステップ定義の側で行う。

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
│   ├── decisions.md      設計判断の記録
│   └── images/           アーキテクチャ図、クラス図などの画像
├── shared/               要件定義と設計の両方で使用する文書
│   ├── ubiquitous-language.md  ユビキタス言語
│   └── glossary.md       対訳表
└── work/                 作業の進め方と記録に関する文書
    └── tasks.md          実装タスク
features/                 .feature
src/main/java/            実装
src/test/java/            起動クラスとステップ定義
```
