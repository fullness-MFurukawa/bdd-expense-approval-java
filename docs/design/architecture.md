# アーキテクチャ

層構成と依存の向き、パッケージ構成、同じ .feature を実行する対象を記述します。設計の判断は開発者が行い、AI はこの文書に従います。判断の理由は `decisions.md` に記録します。

## 1. 層構成

層構成と依存の向きを示すアーキテクチャ図は `images/` に配置し、この文書から参照します。

| 層 | 責務 | 依存してよい層 | 設計の文書 |
|---|---|---|---|
| ドメイン層 | 業務の判断。値オブジェクト、エンティティ、ドメインサービス。 | なし | `domain.md` |
| アプリケーション層 | ユースケースの実行。ドメイン層の呼び出しの順序を制御する。操作する社員の役割の判定を呼び出し、トランザクションを管理する。 | ドメイン層 | `application.md` |
| インフラストラクチャ層 | 永続化、外部との接続。 | ドメイン層、アプリケーション層 | `infrastructure.md` |
| プレゼンテーション層 | API の入出力。HTTP の要求と応答の変換、失敗の応答への変換。 | アプリケーション層、ドメイン層 | `presentation.md` |

依存の向きは、内側（ドメイン層）に向けます。ドメイン層は、Spring と JPA に依存させません。ドメイン層で使用できるのは、Java の標準ライブラリだけです。

プレゼンテーション層は、応答の本文を作るために、ドメイン層の経費申請と値オブジェクトを参照します。経費申請の処理を直接呼び出すことはせず、処理はアプリケーション層を通して呼び出します。

アプリケーション層は、ユースケースのインターフェース（`application.usecase`）と、その実装であるインタラクター（`application.interactor`）に分けます。プレゼンテーション層は、アプリケーション層のうち `application.usecase` と `application.exception` を参照し、`application.interactor` を参照しません（D-069、D-071）。1つのユースケースに、1つのインターフェースと1つのインタラクターを対応させます（D-070）。

アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定では、Spring のアノテーションを使用します。Lombok は使用しません。

OpenAPI のアノテーション（springdoc-openapi、`io.swagger.v3.oas.annotations`）は、プレゼンテーション層だけで使用します。この規則は `LayerDependencyTest` で検証します（D-074）。

ドメインサービスには、ドメイン層で定義したアノテーション `@DomainService` を付けます。このアノテーションは Spring に依存しません。設定（`config`）の `DomainServiceConfiguration` が、`@DomainService` が付いたクラスを Spring に登録します。

### 層に属さない共通のパッケージ（shared）

`shared` は層ではなく、どの層にも属さない共通のパッケージです（D-075）。ドメインモデルが使用せず、複数の層で使用するクラスを置きます。`shared` は、Java の標準ライブラリと `shared` 自身だけに依存します。アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定は、`shared` を参照できます。ドメイン層は、`shared` を参照しません。

データベースへのアクセスの失敗や、データの不整合は、業務上の失敗とは区別し、システムの内部のエラー（`InternalException`）で表します（D-072）。`InternalException` は、`shared.exception` に置きます。ドメインモデルは送出せず、リポジトリの実装（インフラストラクチャ層）とアプリケーション層が送出します。プレゼンテーション層が 500 の応答に変換します（`presentation.md`「4. 失敗の応答」）。メッセージは開発者向けであり、応答には含めません。

| 例外 | 表すもの | 保持する情報 |
|---|---|---|
| システムの内部のエラー（`InternalException`） | データベースへのアクセスの失敗、データの不整合 | 開発者向けのメッセージ。変換した場合は、原因の例外 |

### 層の依存の検証

層の依存は、ArchUnit を使用したテスト `LayerDependencyTest` で検証します（D-068）。検証の対象は `src/main` のクラスだけです。規則は次の8つです。

| 規則 | メソッド名 |
|---|---|
| ドメイン層は、Spring と JPA に依存しない | `domainDoesNotDependOnSpringOrJpa` |
| ドメイン層は、他の層（アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定）に依存しない | `domainDoesNotDependOnOtherLayers` |
| ドメイン層は、Java の標準ライブラリと、ドメイン層自身だけに依存する | `domainDependsOnlyOnJavaStandardLibraryAndItself` |
| アプリケーション層は、インフラストラクチャ層とプレゼンテーション層に依存しない | `applicationDoesNotDependOnInfrastructureOrPresentation` |
| プレゼンテーション層は、インフラストラクチャ層に依存しない | `presentationDoesNotDependOnInfrastructure` |
| プレゼンテーション層は、アプリケーション層のインタラクターに依存しない | `presentationDoesNotDependOnInteractor` |
| プレゼンテーション層以外のクラスは、OpenAPI のアノテーション（`io.swagger..`）に依存しない | `onlyPresentationDependsOnOpenApi` |
| shared は、Java の標準ライブラリと shared 自身だけに依存する | `sharedDependsOnlyOnJavaStandardLibraryAndItself` |

層の規則を変更した場合は、`LayerDependencyTest` も同じ作業の中で更新します。

## 2. パッケージ構成

各層のパッケージは、クラスの種類ごとに分けます（D-071）。同じ種類のクラスを、同じパッケージにまとめます。

```
jp.co.fullness.expense
├── domain                    ドメイン層（段階3から）
│   ├── model                 エンティティ、値オブジェクト
│   ├── service               ドメインサービスと、@DomainService
│   ├── repository            リポジトリのインターフェース（段階6）
│   └── exception             業務上の失敗を表す例外
├── application               アプリケーション層（段階6）
│   ├── usecase               ユースケースのインターフェースと、その入力
│   ├── interactor            ユースケースの実装と、インタラクターの共通の部品
│   └── exception             ユースケースの結果を表す例外
├── infrastructure            インフラストラクチャ層（段階6）
│   ├── entity                JPA 用のクラス
│   ├── repository            Spring Data JPA のインターフェースと、リポジトリの実装
│   └── initializer           起動の際の初期化（サンプルの社員の登録）
├── presentation              プレゼンテーション層（段階6）
│   ├── controller            申請 API の要求を受け取るクラス
│   ├── request               要求の本文
│   ├── response              応答の本文
│   └── handler               例外を失敗の応答に変換するクラス
├── config                    設定。ドメインサービスと時計を Spring に登録する（段階6）
└── shared                    層に属さない共通のパッケージ（D-075）
    └── exception             システムの内部のエラーを表す例外
```

テスト側のパッケージ構成は、次のとおりです。

```
jp.co.fullness.expense
├── DomainCucumberTest        ドメイン層に対して .feature を実行する起動クラス（@api のシナリオを除く）
├── ApiCucumberTest           申請 API に対して .feature を実行する起動クラス
├── LayerDependencyTest       層の依存を検証するテスト（ArchUnit）
├── application.interactor    OperatorRoleFinderTest（D-072）
├── infrastructure.repository JpaExpenseClaimRepositoryTest、JpaEmployeeRepositoryTest（D-072）
├── presentation.handler      ApiExceptionHandlerTest（D-072）
├── presentation.controller   OpenApiDocumentationTest（D-074）
└── steps
    ├── common                ドメイン層と申請 API のステップ定義で共通に使用するパラメータ型
    ├── domain                ドメイン層に対するステップ定義（段階3から段階5）
    └── api                   申請 API に対するステップ定義（段階6）
```

## 3. 同じ .feature を実行する対象

| 実行の対象 | ステップ定義 | 追加する段階 |
|---|---|---|
| ドメイン層 | Java（Cucumber-JVM） | 段階3 |
| 申請 API | Java（Cucumber-JVM） | 段階6 |
| 申請画面 | TypeScript（Cucumber.js + Playwright） | 段階7 |

申請 API に対しては、ステップ定義の側で Spring Boot のアプリケーションを空いているポートで起動し、実際に HTTP で要求を送信します。起動には `cucumber-spring` を使用します。

社員の区別が必要なシナリオには `@api` のタグを付け、申請 API に対してだけ実行します。`DomainCucumberTest` は、`@api` のタグが付いたシナリオを除外します。

