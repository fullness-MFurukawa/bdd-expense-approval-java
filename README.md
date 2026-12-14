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
| `docs/design/decisions.md` | 設計判断の記録 |
| `docs/design/images/` | アーキテクチャ図、クラス図などの画像 |
| `docs/shared/ubiquitous-language.md` | ユビキタス言語（業務担当者と開発者が共有する用語と、その意味） |
| `docs/shared/glossary.md` | 対訳表（要件定義の用語と、設計の実装名を対応づける） |
| `docs/work/tasks.md` | 実装タスク |
| `features/` | .feature |
| `CLAUDE.md` | 規約ファイル |
| `build.gradle`、`src/` | Spring Boot のプロジェクト（Java + Cucumber-JVM） |

## 範囲に含めない事項

このサンプルは、認証を範囲に含めません。申請 API では、操作する社員の識別子を要求のヘッダー `X-Employee-Id` で指定します。実際のシステムでは、認証によって操作する社員を特定する必要があります。

また、参照できる範囲を制限しません。どの社員も、すべての経費申請を参照できます。

## 実行方法

（段階3で追加します。）
