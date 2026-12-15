# プレゼンテーション層の設計

申請 API の入出力を記述します。クラス名は、対訳表（`../shared/glossary.md`）に従います。

## 1. 構成

プレゼンテーション層のクラスは、`jp.co.fullness.expense.presentation` の配下に、クラスの種類ごとに分けて配置します（D-071）。

プレゼンテーション層は、アプリケーション層のうち `application.usecase`（7つのユースケースのインターフェース、`ClaimContent`）と `application.exception`（`ExpenseClaimNotFoundException`）を参照し、`application.interactor` を参照しません（D-069、D-070、D-071）。

| パッケージ | クラス | 責務 |
|---|---|---|
| `presentation.controller` | `ExpenseClaimController` | 申請 API の要求を受け取り、ユースケースを呼び出す。7つのユースケースのインターフェース（`SubmitExpenseClaimUseCase` など）を受け取る |
| `presentation.request` | `ClaimContentRequest` | 申請と再申請の要求の本文。入力の形式を検証する |
| `presentation.response` | `ExpenseClaimResponse` | 応答の本文 |
| `presentation.handler` | `ApiExceptionHandler` | 例外を Problem Details（RFC 9457）に変換する |

要求の本文の変換（`ClaimContentRequest.toContent`）と、応答の本文の作成（`ExpenseClaimResponse.from`）は、`presentation.controller` から呼び出すため、`public` とします（D-071）。

## 2. API

| ユースケース | メソッドとパス | 要求の本文 | 成功の応答 |
|---|---|---|---|
| REQ-1 申請する | `POST /api/expense-claims` | 経費申請の内容 | 201。`Location` ヘッダーに `/api/expense-claims/{id}` を含める |
| REQ-2 承認する | `POST /api/expense-claims/{id}/approval` | なし | 200 |
| REQ-3 差し戻す | `POST /api/expense-claims/{id}/send-back` | なし | 200 |
| REQ-4 修正して再申請する | `POST /api/expense-claims/{id}/resubmission` | 経費申請の内容 | 200 |
| REQ-5 参照する | `GET /api/expense-claims/{id}` | なし | 200 |
| REQ-6 取り下げる | `POST /api/expense-claims/{id}/withdrawal` | なし | 200 |
| REQ-7 精算する | `POST /api/expense-claims/{id}/settlement` | なし | 200 |

成功した場合は、いずれも経費申請を応答の本文として返します。

### 操作する社員

認証は範囲に含めません。操作する社員の識別子は、要求のヘッダー `X-Employee-Id` で指定します。

## 3. 本文の形式

### 経費申請の内容（要求）

```json
{
  "type": "TRANSPORTATION",
  "amount": 10000,
  "incurredOn": "2027-09-15",
  "description": "業務のための経費",
  "receiptAttached": true
}
```

### 経費申請（応答）

```json
{
  "id": "1b4e28ba-2fa1-11d2-883f-0016d3cca427",
  "applicantId": "E001",
  "type": "TRANSPORTATION",
  "amount": 10000,
  "incurredOn": "2027-09-15",
  "description": "業務のための経費",
  "receiptAttached": true,
  "status": "PENDING_APPROVAL",
  "approvalRoute": ["SUPERVISOR"],
  "nextApprover": "SUPERVISOR"
}
```

- 種別、状態、役割は、列挙の値の名前で表す（対訳表「列挙の値」）。
- 金額は整数、日付は `yyyy-MM-dd` の形で表す。
- 承認ルートは、役割の名前を承認の順序に並べた配列で表す。
- 次の承認者がいない場合、`nextApprover` は `null` とする。

## 4. 失敗の応答

失敗の応答は、Problem Details（RFC 9457）の形式とします。`type` と `title` は、Spring の `ProblemDetail` の既定値を使用します。`type` は設定せず、応答に含めません。RFC 9457 では、`type` を省略した場合は `about:blank` と同じ意味になります。`title` は HTTP の理由句とします（D-062）。

| 失敗 | 状態コード | 追加する情報 | 対応するフロー |
|---|---|---|---|
| 申請を受け付けない（`ClaimRejectedException`） | 422 | `reason` に受け付けない理由（列挙の値の名前）、`detail` に通知する文面 | REQ-1-E1 から REQ-1-E4、REQ-4-E3 |
| 操作を受け付けない（`OperationNotAllowedException`） | 409 | なし。文面は含めない | REQ-2 から REQ-7 の例外フロー（REQ-4-E3 を除く） |
| 経費申請が存在しない（`ExpenseClaimNotFoundException`） | 404 | なし | REQ-5-E1 |
| 入力の形式の誤り | 400 | なし。文面は定めない | REQ-1-E5 |
| システムの内部のエラー（`InternalException`）と、扱っていない例外 | 500 | なし。文面は含めない | なし（技術的な異常） |

409 では、「次の承認者でない」と「状態が異なる」を区別しません。区別するかどうかは、段階7で検討します。

### 入力の形式の誤り（400）

次の場合を、入力の形式の誤りとします。

- 経費申請の内容の項目（種別、金額、発生日、摘要、領収書の有無）のいずれかが入力されていない。摘要が空の場合を含む。
- 規程にない種別が指定された。

入力の形式の検証は、要求の本文（`ClaimContentRequest`）に Bean Validation の制約を付けて行います（D-066）。5つの項目は `@NotNull` とし、摘要は `@NotEmpty` とします。規程にない種別は、本文を読み取る際に列挙の値に変換できず、入力の形式の誤りとなります。検証は、アプリケーション層を呼び出す前に行うため、申請の検証（REQ-1-E1 から REQ-1-E4）より先に判定されます。

### システムの内部のエラー（500）

`ApiExceptionHandler` は、システムの内部のエラー（`InternalException`）と、扱っていない例外（`Exception`）を、同じ 500 の Problem Details に変換します（D-072）。

- 応答には、`status` と `title`（"Internal Server Error"）だけを含めます。`detail` は含めません。データベースの詳細（SQL、表の名前、原因の例外のメッセージ）を応答に含めないためです。
- 原因は、SLF4J の `Logger` で、ERROR のレベルでログに出力します。ログの文は「システムの内部のエラー」とし、例外のスタックトレース（原因の例外を含む）を出力します。ログの出力は `ApiExceptionHandler` だけで行い、リポジトリでは出力しません。
- トランザクションの開始とコミットの際のエラーは、`InternalException` には変換されず、扱っていない例外として 500 になります。
- プレゼンテーション層は、Spring や JPA のデータベースへのアクセスの例外の型を参照しません。
- 400、404、409、422 の失敗は、より具体的な型の処理（継承元の処理を含む）が優先されるため、従来どおりの応答になります。

### 技術的な異常

次の場合は、受け入れ基準で定めた業務の規則ではなく、技術的な異常への対処です。シナリオでは確認しません（D-050）。

| 場合 | 状態コード |
|---|---|
| ヘッダー `X-Employee-Id` が指定されていない | 400 |
| 登録されていない社員が指定された | 409（操作を受け付けない） |
| 経費申請の識別子の形式が誤っている（`UUID` でない） | 404（存在しない経費申請として扱う） |
| データベースへのアクセスの失敗、データの不整合 | 500（システムの内部のエラー。D-072） |
