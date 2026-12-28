# アーキテクチャ

層構成と依存の向き、パッケージ構成を記述します。テストの構成は `testing.md` に記述します。設計の判断は開発者が行い、AI はこの文書に従います。判断の理由は `decisions.md` に記録します。

## 1. 層構成

層構成と依存の向きを、次のアーキテクチャ図に示します。

![アーキテクチャ図](images/architecture.png)

- 図は、役割の名前で、層と要素の種類の関係を示します。個々のクラスの関係は、`domain.md` の図が示します。
- 図の Domain Service から集約ルートへの線は、ドメインサービスが、ドメイン層のモデル（エンティティと値オブジェクト）を使用する関係を、集約ルートへの1本の線で代表して示します（D-102）。申請の検証（`SubmissionPolicy`）と承認ルートの決定（`ApprovalRoutePolicy`）は、経費申請の集約に属する値オブジェクト（金額、経費の種別、承認ルート）を使用します。役割の判定（`ApproverRoleResolver`）は、エンティティである社員（`Employee`）を使用します。
- 経費申請（`ExpenseClaim`）が、申請する処理と再申請する処理で、申請の検証と承認ルートの決定を引数として受け取る関係（D-045）は、図では省いています。
- 申請の検証と承認ルートの決定は、経費申請を参照しません。そのため、クラスの単位では、依存は循環していません。

| 層 | 責務 | 依存してよい層 | 設計の文書 |
|---|---|---|---|
| ドメイン層 | 業務の判断。値オブジェクト、エンティティ、ドメインサービス。 | なし | `domain.md` |
| アプリケーション層 | ユースケースの実行。ドメイン層の呼び出しの順序を制御する。操作する社員の役割の判定を呼び出し、トランザクションを管理する。 | ドメイン層 | `application.md` |
| インフラストラクチャ層 | 永続化、外部との接続。 | ドメイン層、アプリケーション層 | `infrastructure.md` |
| プレゼンテーション層 | API の入出力。HTTP の要求と応答の変換、失敗の応答への変換。 | アプリケーション層、ドメイン層（例外だけ） | `presentation.md` |

依存の向きは、内側（ドメイン層）に向けます。ドメイン層は、Spring と JPA に依存させません。ドメイン層で使用できるのは、Java の標準ライブラリだけです。

プレゼンテーション層とアプリケーション層は、ユースケースの入力（Command）と出力（Result）でやり取りします（D-095）。プレゼンテーション層は、ドメイン層のうち例外（`domain.exception`）だけを参照します。要求と応答の本文の種別、状態、役割には、プレゼンテーション層の列挙を使用します（D-096）。経費申請の処理を直接呼び出すことはせず、処理はアプリケーション層を通して呼び出します。

アプリケーション層は、ユースケースのインターフェイス（`application.usecase`）と、その実装であるインタラクター（`application.interactor`）に分けます。プレゼンテーション層は、アプリケーション層のうち `application.usecase`、`application.command`、`application.result`、`application.exception` を参照し、`application.interactor` と `application.adapter` を参照しません（D-069、D-071、D-095、D-096）。1つのユースケースに、1つのインターフェイスと1つのインタラクターを対応させます（D-070）。

アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定では、Spring のアノテーションを使用します。Lombok は使用しません。

OpenAPI のアノテーション（springdoc-openapi、`io.swagger.v3.oas.annotations`）は、プレゼンテーション層だけで使用します。この規則は `LayerDependencyTest` で検証します（D-074）。

ドメインサービスには、ドメイン層で定義したアノテーション `@DomainService` を付けます。このアノテーションは Spring に依存しません。設定（`config`）の `DomainServiceConfiguration` が、`@DomainService` が付いたクラスを Spring に登録します。

Factory の実装には、ドメイン層で定義したアノテーション `@DomainFactory` を付けます。このアノテーションも Spring に依存しません。設定の `DomainFactoryConfiguration` が、`@DomainFactory` が付いたクラスを Spring に登録します（D-094）。

### 層に属さない共通のパッケージ（shared）

`shared` は層ではなく、どの層にも属さない共通のパッケージです（D-075）。ドメインモデルが使用せず、複数の層で使用するクラスを置きます。`shared` は、Java の標準ライブラリと `shared` 自身だけに依存します。アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定は、`shared` を参照できます。ドメイン層は、`shared` を参照しません。

データベースへのアクセスの失敗や、データの不整合は、業務上の失敗とは区別し、システムの内部のエラー（`InternalException`）で表します（D-072）。`InternalException` は、`shared.exception` に置きます。ドメインモデルは送出せず、リポジトリの実装（インフラストラクチャ層）とアプリケーション層が送出します。プレゼンテーション層が 500 の応答に変換します（`presentation.md`「4. 失敗の応答」）。メッセージは開発者向けであり、応答には含めません。

| 例外 | 表すもの | 保持する情報 |
|---|---|---|
| システムの内部のエラー（`InternalException`） | データベースへのアクセスの失敗、データの不整合 | 開発者向けのメッセージ。変換した場合は、原因の例外 |

層をまたぐモデルの変換は、各層の Adapter が担当します（D-093）。変換のインターフェイスは、`shared.adapter` に置きます。各層の Adapter は、これを実装し、その層の `adapter` パッケージに置きます。この規則は `LayerDependencyTest` で検証します。

| インターフェイス | 処理 |
|---|---|
| `Adapter<S, T>` | 変換元 `S` を変換先 `T` に変換する（`convert`） |
| `BidirectionalAdapter<S, T>` | `Adapter<S, T>` を継承し、変換先 `T` から変換元 `S` を復元する（`restore`） |

### 層の依存の検証

層の依存は、ArchUnit を使用したテスト `LayerDependencyTest` で検証します（D-068）。検証の対象は `src/main` のクラスだけです。規則は次の12個です。

| 規則 | メソッド名 |
|---|---|
| ドメイン層は、Spring と JPA に依存しない | `domainDoesNotDependOnSpringOrJpa` |
| ドメイン層は、他の層（アプリケーション層、インフラストラクチャ層、プレゼンテーション層、設定）に依存しない | `domainDoesNotDependOnOtherLayers` |
| ドメイン層は、Java の標準ライブラリと、ドメイン層自身だけに依存する | `domainDependsOnlyOnJavaStandardLibraryAndItself` |
| アプリケーション層は、インフラストラクチャ層とプレゼンテーション層に依存しない | `applicationDoesNotDependOnInfrastructureOrPresentation` |
| プレゼンテーション層は、インフラストラクチャ層に依存しない | `presentationDoesNotDependOnInfrastructure` |
| プレゼンテーション層は、アプリケーション層のインタラクターに依存しない | `presentationDoesNotDependOnInteractor` |
| プレゼンテーション層は、ドメイン層の `domain.model`、`domain.service`、`domain.repository`、`domain.factory` に依存しない | `presentationDoesNotDependOnDomainModel` |
| プレゼンテーション層は、アプリケーション層の Adapter（`application.adapter`）に依存しない | `presentationDoesNotDependOnApplicationAdapter` |
| プレゼンテーション層以外のクラスは、OpenAPI のアノテーション（`io.swagger..`）に依存しない | `onlyPresentationDependsOnOpenApi` |
| shared は、Java の標準ライブラリと shared 自身だけに依存する | `sharedDependsOnlyOnJavaStandardLibraryAndItself` |
| shared の Adapter を実装するクラスは、各層の `adapter` パッケージに置く | `adapterImplementationsResideInAdapterPackage` |
| `ExpenseClaim` のコンストラクタを呼び出すのは、`ExpenseClaim` と `ExpenseClaimFactoryImpl` だけである | `onlyFactoryCreatesExpenseClaim` |

層の規則を変更した場合は、`LayerDependencyTest` も同じ作業の中で更新します。

## 2. パッケージ構成

各層のパッケージは、クラスの種類ごとに分けます（D-071）。同じ種類のクラスを、同じパッケージにまとめます。

```
jp.co.fullness.expense
├── domain                    ドメイン層（段階3から）
│   ├── model                 エンティティ、値オブジェクト、Factory の実装と組み立ての元になる値
│   ├── service               ドメインサービスと、@DomainService
│   ├── factory               Factory のインターフェイスと、@DomainFactory（D-094）
│   ├── repository            リポジトリのインターフェイス（段階6）
│   └── exception             業務上の失敗を表す例外
├── application               アプリケーション層（段階6）
│   ├── usecase               ユースケースのインターフェイス
│   ├── command               ユースケースの入力（Command）（D-095）
│   ├── result                ユースケースの出力（Result）（D-095）
│   ├── adapter               Command からドメイン層の値への変換と、経費申請から Result への変換を担当する Adapter（D-095）
│   ├── interactor            ユースケースの実装と、インタラクターの共通の部品
│   └── exception             ユースケースの結果を表す例外
├── infrastructure            インフラストラクチャ層（段階6）
│   ├── adapter               ドメイン層のクラスと JPA 用のクラスを相互に変換する Adapter（D-093）
│   ├── entity                JPA 用のクラス
│   ├── repository            Spring Data JPA のインターフェイスと、リポジトリの実装
│   └── initializer           起動の際の初期化（サンプルの社員の登録）
├── presentation              プレゼンテーション層（段階6）
│   ├── controller            申請 API の要求を受け取るクラス
│   ├── request               要求の本文
│   ├── response              応答の本文
│   ├── adapter               要求の本文から Command への変換と、Result から応答の本文への変換を担当する Adapter（D-096）
│   ├── value                 要求と応答の本文で使用する列挙（D-096）
│   └── handler               例外を失敗の応答に変換するクラス
├── config                    設定。ドメインサービス、Factory、時計を Spring に登録する（段階6）
└── shared                    層に属さない共通のパッケージ（D-075）
    ├── adapter               変換のインターフェイス（D-093）
    └── exception             システムの内部のエラーを表す例外
```

テスト側のパッケージ構成は、`src/main` のパッケージに揃えます。詳細は `testing.md`「1. テストの構成」に記述します（D-076）。
