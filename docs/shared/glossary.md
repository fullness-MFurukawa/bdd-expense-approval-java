# 対訳表

ユビキタス言語の用語と、実装名の対応を定めます。クラス名、属性名、メソッド名、列挙の値は、この表に従って記述します。表に無い名前が必要になった場合は、名前を付ける前に確認してください。

用語の意味は、ユビキタス言語（`ubiquitous-language.md`）に記述し、この文書には記述しません。新しい用語が必要になった場合や、用語の意味を変更する必要が生じた場合は、ユビキタス言語への追加または変更を先に確認してください。

「ユビキタス言語」の列には、ユビキタス言語の用語を記述します。この列の「—」は、実装のために設けた名前で、対応する用語がないことを表します。「Java」の列には、このプロジェクトでの実装名を記述します。「備考」の列には、実装に関する事項（型の扱い、処理の委譲、対応するフローなど）だけを記述します。

## ドメインモデル

| ユビキタス言語 | 分類 | Java | 備考 |
|---|---|---|---|
| 経費申請 | エンティティ（集約ルート） | `ExpenseClaim` | 申請の内容、状態、承認ルート、承認の記録を保持する。 |
| 金額 | 値オブジェクト | `Money` | 円単位の整数を保持する。下限の検証は行わない（申請の検証で扱う）。 |
| 経費の種別 | 値オブジェクト（列挙） | `ExpenseType` | |
| 経費申請の状態 | 値オブジェクト（列挙） | `ClaimStatus` | |
| 承認者の役割 | 値オブジェクト（列挙） | `ApproverRole` | |
| 承認ルート | 値オブジェクト | `ApprovalRoute` | |
| 承認ルートの決定 | ドメインサービス | `ApprovalRoutePolicy` | |
| 申請の検証 | ドメインサービス | `SubmissionPolicy` | |
| 受け付けない理由 | 値オブジェクト（列挙） | `RejectionReason` | 通知する文面を保持する。 |
| 社員の識別子 | 値オブジェクト | `EmployeeId` | |

## 列挙の値

| ユビキタス言語 | 所属 | Java |
|---|---|---|
| 交通費 | `ExpenseType` | `TRANSPORTATION` |
| 会議費 | `ExpenseType` | `MEETING` |
| 備品 | `ExpenseType` | `EQUIPMENT` |
| 交際費 | `ExpenseType` | `ENTERTAINMENT` |
| 承認待ち | `ClaimStatus` | `PENDING_APPROVAL` |
| 差戻し | `ClaimStatus` | `RETURNED` |
| 承認済み | `ClaimStatus` | `APPROVED` |
| 精算済み | `ClaimStatus` | `SETTLED` |
| 取下げ済み | `ClaimStatus` | `WITHDRAWN` |
| 上長 | `ApproverRole` | `SUPERVISOR` |
| 部門長 | `ApproverRole` | `DEPARTMENT_HEAD` |
| 経理 | `ApproverRole` | `ACCOUNTING` |
| 金額が下限に満たない | `RejectionReason` | `AMOUNT_BELOW_MINIMUM` |
| 発生日が未来の日付である | `RejectionReason` | `INCURRED_DATE_IN_FUTURE` |
| 申請期限を過ぎている | `RejectionReason` | `DEADLINE_PASSED` |
| 領収書が添付されていない | `RejectionReason` | `RECEIPT_REQUIRED` |

## 属性

| ユビキタス言語 | 所属 | Java | 型 | 備考 |
|---|---|---|---|---|
| 申請者 | `ExpenseClaim` | `applicantId` | `EmployeeId` | |
| 種別 | `ExpenseClaim` | `type` | `ExpenseType` | |
| 金額 | `ExpenseClaim` | `amount` | `Money` | |
| 発生日 | `ExpenseClaim` | `incurredOn` | `LocalDate` | |
| 摘要 | `ExpenseClaim` | `description` | `String` | |
| 領収書の有無 | `ExpenseClaim` | `receiptAttached` | `boolean` | |
| 状態 | `ExpenseClaim` | `status` | `ClaimStatus` | |
| 承認ルート | `ExpenseClaim` | `approvalRoute` | `ApprovalRoute` | |
| 承認の記録 | `ExpenseClaim` | `approvedRoles` | `List<ApproverRole>` | |
| — | `Money` | `value` | `long` | 実装のために設けた。対応する用語はない。 |
| — | `EmployeeId` | `value` | `String` | 実装のために設けた。対応する用語はない。 |
| — | `ApprovalRoute` | `roles` | `List<ApproverRole>` | 承認の順序で保持する。実装のために設けた。対応する用語はない。 |
| 文面 | `RejectionReason` | `message` | `String` | 要件定義の REQ-1-E1 から REQ-1-E4 の受け入れ基準の文面と、一字一句一致させる。 |
| 受け付けない理由 | `ClaimRejectedException` | `reason` | `RejectionReason` | |

## 処理

| ユビキタス言語 | 所属 | Java | 引数と戻り値 | 備考 |
|---|---|---|---|---|
| 申請する | `ExpenseClaim` | `submit` | 引数は、申請者、種別、金額、発生日、摘要、領収書の有無、申請日。戻り値は、承認待ちの `ExpenseClaim`。 | 経費申請を生成する処理である。REQ-1 |
| 承認する | `ExpenseClaim` | `approve` | 引数は、操作する承認者の役割（`ApproverRole`）。 | REQ-2 |
| 差し戻す | `ExpenseClaim` | `sendBack` | 引数は、操作する承認者の役割（`ApproverRole`）。 | REQ-3 |
| 修正して再申請する | `ExpenseClaim` | `resubmit` | 引数は、操作する社員（`EmployeeId`）、修正後の種別、金額、発生日、摘要、領収書の有無、再申請の日。 | REQ-4 |
| 取り下げる | `ExpenseClaim` | `withdraw` | 引数は、操作する社員（`EmployeeId`）。 | REQ-6 |
| 精算する | `ExpenseClaim` | `settle` | 引数は、操作する承認者の役割（`ApproverRole`）。 | REQ-7 |
| 次の承認者 | `ExpenseClaim` | `nextApprover` | 戻り値は、次の承認者の役割。次の承認者がいない場合は、値がないことを表す。 | REQ-2、REQ-5 |
| 承認ルートの決定 | `ApprovalRoutePolicy` | `decide` | 引数は、種別（`ExpenseType`）、金額（`Money`）。戻り値は `ApprovalRoute`。 | REQ-1-B、REQ-1-A1 から REQ-1-A3、REQ-4-A1。基準額はこのクラスにまとめる。 |
| 申請の検証 | `SubmissionPolicy` | `validate` | 引数は、金額（`Money`）、発生日（`LocalDate`）、領収書の有無（`boolean`）、申請日（`LocalDate`）。戻り値はなし。受け付けない場合は `ClaimRejectedException` を送出する。 | REQ-1-E1 から REQ-1-E4、REQ-4-E3。検証の順序はこのクラスにまとめる。 |
| 次の承認者 | `ApprovalRoute` | `nextApprover` | 引数は、承認の記録（`List<ApproverRole>`）。戻り値は `Optional<ApproverRole>`。承認ルートのすべての役割が承認した場合は空。 | REQ-2。`ExpenseClaim.nextApprover` は、この処理に委ねる。 |
| — | `Money` | `isGreaterThan` | 引数は、比べる金額（`Money`）。戻り値は `boolean`。 | 基準額との比較に使用する。「以下」は、この結果の否定で表す。実装のために設けた。対応する用語はない。 |

## 例外

| ユビキタス言語 | Java | 備考 |
|---|---|---|
| 申請を受け付けない | `ClaimRejectedException` | 受け付けない理由（`RejectionReason`）を保持する。 |
| 操作を受け付けない | `OperationNotAllowedException` | 文面は保持しない。 |

## ステップ定義

ステップ定義は、テスト側の `jp.co.fullness.expense.steps.domain` の `ExpenseClaimSteps` に配置します。

| 種別 | ステップ文 | メソッド名 |
|---|---|---|
| 前提 | 今日は {日付} である | `todayIs` |
| 前提 | 申請者が {金額} の {種別} を申請した | `applicantSubmitted` |
| もし | {役割}が経費申請を承認する | `approverApproves` |
| ならば | 経費申請は承認済みになる | `claimIsApproved` |
| ならば | 経費申請は{役割}の承認待ちになる | `claimIsPendingApprovalBy` |
| もし | 申請者が {金額} の {種別} を申請する | `applicantSubmits` |
| ならば | 承認ルートは {承認ルート} になる | `approvalRouteIs` |
| 前提 | {役割}が経費申請を承認した | `approverApproved` |
| ならば | 承認は受け付けられない | `approvalIsNotAllowed` |
| ならば | 経費申請は{役割}の承認待ちのままである | `claimRemainsPendingApprovalBy` |
| ならば | 経費申請は承認済みのままである | `claimRemainsApproved` |
| もし | 申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で申請する | `applicantSubmitsWithDetails` |
| ならば | 申請は受け付けられる | `submissionIsAccepted` |
| ならば | 申請は{受け付けない理由}ため受け付けられない | `submissionIsRejectedBecause` |
| ならば | {文面}と通知される | `messageIsNotified` |
| 前提 | {役割}が経費申請を差し戻した | `approverSentBack` |
| もし | {役割}が経費申請を差し戻す | `approverSendsBack` |
| ならば | 経費申請は差戻しになる | `claimIsReturned` |
| ならば | 差戻しは受け付けられない | `sendBackIsNotAllowed` |
| ならば | 経費申請は差戻しのままである | `claimRemainsReturned` |
| 前提 | 申請者が {金額} の {種別} で再申請した | `applicantResubmitted` |
| もし | 申請者が {金額} の {種別} で再申請する | `applicantResubmits` |
| もし | 申請者でない社員が {金額} の {種別} で再申請する | `nonApplicantResubmits` |
| ならば | 再申請は受け付けられない | `resubmissionIsNotAllowed` |
| もし | 申請者が 発生日 {日付}、金額 {金額}、領収書 {領収書} で再申請する | `applicantResubmitsWithDetails` |
| ならば | 再申請は受け付けられる | `resubmissionIsAccepted` |
| ならば | 再申請は{受け付けない理由}ため受け付けられない | `resubmissionIsRejectedBecause` |
| 前提 | 申請者が {日付} に、発生日 {日付} で申請した | `applicantSubmittedOn` |
| 前提 | 申請者が経費申請を取り下げた | `applicantWithdrew` |
| もし | 申請者が経費申請を取り下げる | `applicantWithdraws` |
| もし | 申請者でない社員が経費申請を取り下げる | `nonApplicantWithdraws` |
| ならば | 経費申請は取下げ済みになる | `claimIsWithdrawn` |
| ならば | 取り下げは受け付けられない | `withdrawalIsNotAllowed` |
| ならば | 経費申請は取下げ済みのままである | `claimRemainsWithdrawn` |
| 前提 | {役割}が経費申請を精算した | `approverSettled` |
| もし | {役割}が経費申請を精算する | `approverSettles` |
| ならば | 経費申請は精算済みになる | `claimIsSettled` |
| ならば | 精算は受け付けられない | `settlementIsNotAllowed` |
| ならば | 経費申請は精算済みのままである | `claimRemainsSettled` |
| ならば | その操作は受け付けられない | `operationIsNotAllowed` |

「再申請は受け付けられる」は、受け付けられたことに加えて、経費申請が上長の承認待ちであることを照合します。「再申請は{受け付けない理由}ため受け付けられない」は、受け付けない理由に加えて、経費申請が差戻しのままであることを照合します。シナリオアウトラインの行ごとに、続く「かつ」のステップを変えられないためです。

「その操作は受け付けられない」は、操作の種類によらず、操作を受け付けない例外（`OperationNotAllowedException`）が保持されていることだけを照合します。「もし <操作>」の行ごとに操作が変わるシナリオアウトラインで使用します。

### パラメータ型

パラメータ型は、テスト側の `jp.co.fullness.expense.steps.common` の `ParameterTypes` に配置します。ドメイン層と申請 API のステップ定義で共通に使用します。種別、役割、受け付けない理由の日本語の名称は、「列挙の値」の表に従って変換します。

| パラメータ型 | 受け付ける文字列 | 変換後の型 | メソッド名 |
|---|---|---|---|
| {日付} | 「2027年9月15日」の形。月と日は1桁または2桁。 | `LocalDate` | `date` |
| {金額} | 「10,000円」の形。カンマは省略できる。マイナスの符号を許す。 | `Money` | `money` |
| {種別} | 交通費、会議費、備品、交際費 | `ExpenseType` | `expenseType` |
| {役割} | 上長、部門長、経理 | `ApproverRole` | `approverRole` |
| {承認ルート} | 役割（上長、部門長、経理）を承認の順序に並べ、読点「、」で区切ったもの。例：「上長、部門長、経理」 | `ApprovalRoute` | `approvalRoute` |
| {領収書} | あり、なし | `boolean` | `receiptAttached` |
| {受け付けない理由} | 金額が下限に満たない、発生日が未来の日付である、申請期限を過ぎている、領収書が添付されていない | `RejectionReason` | `rejectionReason` |
| {文面} | 「」で囲んだ文字列。例：「金額は1円以上で入力してください。」 | `String`（「」の中だけ） | `message` |
