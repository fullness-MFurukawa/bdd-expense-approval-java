# インフラストラクチャ層の設計

永続化を記述します。クラス名は、対訳表（`../shared/glossary.md`）に従います。

## 1. 構成

インフラストラクチャ層のクラスは、`jp.co.fullness.expense.infrastructure` の配下に、クラスの種類ごとに分けて配置します（D-071）。

| パッケージ | クラス | 責務 |
|---|---|---|
| `infrastructure.adapter` | `ExpenseClaimEntityAdapter` | 経費申請と `ExpenseClaimEntity` を相互に変換する（D-093） |
| | `EmployeeEntityAdapter` | 社員と `EmployeeEntity` を相互に変換する（D-093） |
| `infrastructure.entity` | `ExpenseClaimEntity` | 経費申請を保存する JPA 用のクラス。値の保持だけを担当する |
| | `EmployeeEntity` | 社員を保存する JPA 用のクラス。値の保持だけを担当する |
| `infrastructure.repository` | `ExpenseClaimJpaRepository`、`EmployeeJpaRepository` | Spring Data JPA のインターフェイス |
| | `JpaExpenseClaimRepository` | ドメイン層の `ExpenseClaimRepository` の実装 |
| | `JpaEmployeeRepository` | ドメイン層の `EmployeeRepository` の実装 |
| `infrastructure.initializer` | `SampleEmployeeLoader` | 起動の際に、サンプルの社員を登録する |

JPA 用のクラスは、値の保持だけを担当します。変換の処理は持たず、Adapter が使用するために、すべての項目を受け取る `public` のコンストラクタと getter を持ちます。setter は設けません（D-093）。Adapter は `@Component` を付け、Spring に登録します。

## 2. JPA 用のクラスと、ドメイン層のクラスの分離

JPA 用のクラスは、ドメイン層のクラスとは別に作成します。ドメイン層のクラスには、JPA のアノテーションを付けません。

ドメイン層のクラスと JPA 用のクラスの相互の変換は、Adapter（`BidirectionalAdapter` の実装）が行います（D-093）。リポジトリの実装は、Adapter を使用して変換します。

- 保存する（`convert`）：経費申請の属性を、JPA 用のクラスに写す。
- 取得する（`restore`）：JPA 用のクラスの内容から `ExpenseClaimSnapshot` を作成し、Factory の `create` で経費申請を組み立てる。検証と承認ルートの決定は行わない。Adapter は、Factory をインターフェイスの型（`Factory<ExpenseClaimSnapshot, ExpenseClaim>`）で受け取る（D-094）。

| 経費申請の属性 | 保存の形 |
|---|---|
| 経費申請の識別子 | `UUID` の主キー |
| 申請者 | 社員の識別子の文字列 |
| 種別、状態 | 列挙の値の名前（文字列） |
| 金額 | 整数 |
| 発生日 | 日付 |
| 承認ルート、承認の記録 | 承認者の役割の名前の、順序付きの集まり（`@ElementCollection` と `@OrderColumn`） |

### データベースへのアクセスのエラー

リポジトリの実装は、データベースへのアクセスの例外（Spring の `DataAccessException`）を捕まえ、原因の例外を保持した `InternalException`（`shared.exception`）に変換します（D-072、D-075）。上位の層は、Spring や JPA の例外の型に依存しません。

- 保存する処理は、`saveAndFlush` で直ちにデータベースに反映します。制約違反などを、トランザクションのコミットまで持ち越さず、リポジトリの処理の中で検出して変換するためです。
- トランザクションの開始とコミットの際のエラーは、リポジトリの処理の外で発生するため、変換しません。プレゼンテーション層の `ApiExceptionHandler` が、扱っていない例外として 500 にします（`presentation.md`「システムの内部のエラー（500）」）。

## 3. データベース

H2 をメモリ上で使用します。表は、起動の際に JPA 用のクラスから生成します。

| 表 | 内容 | JPA 用のクラス |
|---|---|---|
| `expense_claim` | 経費申請 | `ExpenseClaimEntity` |
| `expense_claim_approval_route` | 承認ルート（承認者の役割と、順序） | `ExpenseClaimEntity` の `@ElementCollection` |
| `expense_claim_approved_role` | 承認の記録（承認者の役割と、順序） | `ExpenseClaimEntity` の `@ElementCollection` |
| `employee` | 社員 | `EmployeeEntity` |

## 4. サンプルの社員

起動の際に、`SampleEmployeeLoader`（`ApplicationRunner`）が次の社員を登録します。社員は名前を持ちません。コントローラの結合テストでアプリケーションの全体を起動した場合にも登録されますが、シナリオの開始の前に表を空にするため、シナリオの結果には影響しません（D-057、D-063、D-080）。リポジトリの実装とインタラクターの結合テストでは、登録されません（`testing.md`「2. 層ごとのテストの水準」）。

| 社員の識別子 | 上長 | 部門長 | 経理部門の担当者 |
|---|---|---|---|
| `E001`（申請者） | `E002` | `E003` | いいえ |
| `E002`（上長） | なし | なし | いいえ |
| `E003`（部門長） | なし | なし | いいえ |
| `E004`（経理） | なし | なし | はい |

インタラクターとコントローラの結合テストでは、ステップ定義が、これとは別の識別子で社員を登録します。シナリオの開始の前に、経費申請と社員の表を、Spring Data JPA のインターフェイスの `deleteAll()` で空にします。ドメイン層のリポジトリには、削除の処理を加えません。
