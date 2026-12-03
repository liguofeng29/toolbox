# JSON 整形: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 初版（2026-12-03）
`./gradlew spotlessApply build` 成功（全 100 テスト合格）。アプリを起動し、curl で整形・誤りの表示を確認した。ブラウザでの画面確認（スクリーンショット）はこの環境では行えなかったため、見た目は PO の手動確認に回す。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToJsonFormatter` |
| AC-02 | ✅ 自動 | `JsonFormatterControllerTest.ac02_*`（`maxlength="16384"`、インデント 4 が選択済み、結果欄・［コピー］なし） |
| AC-03 | ✅ 自動 | `JacksonJsonFormatterTest.ac03_*`（インデント 4）、`JsonFormatterControllerTest.ac03_*`（結果・「正しい JSON です」・入力が残る） |
| AC-03b | ✅ 自動 | `JacksonJsonFormatterTest.ac03b_*`（2・タブ）、`JsonFormatterControllerTest.ac03b_*`（選んだインデントが残る） |
| AC-04 | ✅ 自動 | `JacksonJsonFormatterTest.ac04_*`、`JsonFormatterControllerTest.ac04_*` |
| AC-05 | ✅ 自動 | `JacksonJsonFormatterTest.ac05_*`（3 行目 17 文字目・説明・抜粋・`^`）、`JsonSyntaxErrorTest`、`JsonFormatterControllerTest.ac05_*`（結果欄なし・入力が残る） |
| AC-06 | ✅ 自動 | `JacksonJsonFormatterTest.ac06_*`（コメント 2 種・末尾のカンマ 2 種・シングルクォート 2 種、場所と説明） |
| AC-07 | ✅ 自動 | `JsonInputTest.ac07_*`、`JsonFormatterControllerTest.ac07_*` |
| AC-08 | ✅ 自動 | `JsonInputTest.ac08_*`（16384 文字は可、16385 文字は不可）、`JsonFormatterControllerTest.ac08_*` |
| AC-09 | ✅ 自動 | `JacksonJsonFormatterTest.ac09_*`（`1.10`・`12345678901234567890`・`1E+3`・キーの順番） |
| AC-10 | ✅ 自動 | `JacksonJsonFormatterTest.ac10_*`（日本語はそのまま、`"`・`\`・改行はエスケープのまま） |
| AC-11 | ✅ 自動 | `JacksonJsonFormatterTest.ac11_*`（別のオブジェクトの同じキーは誤りにしないことも確認） |
| AC-12 | ✅ 開発確認 | JSON 整形のコードにログ出力がないことを確認。ダミーのトークンを含む JSON を送信し、起動ログに出ないことを確認 |
| AC-12b | ✅ 自動 / ⏳ PO 確認待ち | `JsonFormatterControllerTest.ac12b_*`（結果があるときだけボタンが出る）。実際のコピーは手動確認待ち（`localhost` か HTTPS でのみ動く） |
| AC-13 | ⏳ PO 確認待ち | CSS は 900px 以上で 2 列、未満で 1 列、長い行は欄の中で横スクロール。400px・768px・1280px の表示は手動確認待ち |

## v1.1 追加分（2026-12-03）
`./gradlew spotlessApply build` 成功（全テスト合格）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-02 | ✅ 自動 | `JsonFormatterControllerTest.ac02_*`（最初の画面に結果欄・コピーのアイコンがない） |
| AC-03 | ✅ 自動 | `JsonFormatterControllerTest.ac03_*`（正しい JSON のとき、結果欄だけが出てメッセージは出ない） |
| AC-12b | ✅ 自動 / ⏳ PO 確認待ち | `JsonFormatterControllerTest.ac12b_*`（結果欄と同じ箱の中に、ラベル「コピー」付きのアイコンのボタンがある。誤りのときは出ない）。右上に重なって見えること・実際のコピーは手動確認待ち |

## v1.2・v2 追加分（2026-12-03）
`./gradlew spotlessApply build` 成功（全 129 テスト合格）。アプリを起動し、curl で英語・フランス語（→ 日本語）・誤りの表示を確認した。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-12b（v1.2） | ✅ 自動 / ⏳ PO 確認待ち | `JsonFormatterControllerTest.ac12b_*`（「コピーしました」が最初は隠れていて、コピー後に表示・2 秒後に消す処理がある）。実際の表示と消え方は手動確認待ち |
| AC-14 | ✅ 自動 | `JsonFormatterControllerTest.ac14_*`（英語のブラウザで、タイトル・見出し・欄・インデント・ボタン・コピーのラベルが英語、`<html lang="en">`） |
| AC-15 | ✅ 自動 | `JsonFormatterControllerTest.ac15_*`（日本語・フランス語・言語の指定なしで日本語、`<html lang="ja">`） |
| AC-17 | ✅ 自動 | `JsonFormatterControllerTest.ac17_*`（誤りの場所 "Line 3, column 3"、説明、キーの重複、空の入力、長すぎる入力が英語） |
| 文言の漏れ | ✅ 自動 | `JsonFormatterMessagesTest`（すべての誤りの種類・入力の不備に日本語と英語の文言がある。行・列に桁区切りが付かない） |
| AC-01〜AC-13 | ✅ 自動 | 日本語での既存のテストがすべて合格。AC-13（レスポンシブ）は英語の表示も含めて手動確認待ち |

## PO 受け入れ（2026-12-03）
v2（v1.1・v1.2 を含む）を PO が確認し、受け入れ OK となった。⏳ PO 確認待ちだった項目（コピーの動作と「コピーしました」の表示、英語の表示、400px・768px・1280px の表示、エラー表示の見た目）も PO の確認で完了。
