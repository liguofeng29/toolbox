# 正規表現テスター: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 初版（2026-12-03）
`./gradlew spotlessApply build` 成功（全テスト合格）。アプリを起動し、curl で一致の表示とログを確認した。ブラウザでの画面確認は、この環境では行えないため PO の手動確認に回す。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToRegexTester` |
| AC-02 | ✅ 自動 | `RegexTesterControllerTest.ac02_*` |
| AC-03 | ✅ 自動 | `RegexTesterTest.ac03_*`（位置・グループ・強調の区切り）、`RegexTesterControllerTest.ac03_*`（「2 件一致」、`<mark>`、1 行目 1 文字目・11 文字目、入力が残る） |
| AC-04 | ✅ 自動 | `RegexTesterTest.ac04_*`（名前付きグループ、一致しなかったグループは値なし）、`RegexTesterControllerTest.ac04_*` |
| AC-05 | ✅ 自動 | `RegexTesterTest.ac05_*`、`RegexTesterControllerTest.ac05_*` |
| AC-06〜AC-08 | ✅ 自動 | `RegexTesterTest.ac06_*`〜`ac08_*`（オプションのオン・オフ、2 行目 1 文字目）、`RegexTesterControllerTest.ac06_*`（オンのまま残る） |
| AC-09 | ✅ 自動 | `RegexTesterTest.ac09_*`、`RegexTesterControllerTest.ac09_*`（場所・`^`・詳細） |
| AC-10 | ✅ 自動 | `RegexTesterTest.ac10_*`（差し替えた時計で打ち切り、実際の時計でも 3 秒以内に打ち切り）、`RegexTesterControllerTest.ac10_*`（メッセージ） |
| AC-11 | ✅ 自動 | `RegexTesterTest.ac11_*`、`RegexTesterControllerTest.ac11_*`（「（空）」、強調は `aa` だけ） |
| AC-12 | ✅ 自動 | `RegexTesterTest.ac12_*`、`RegexTesterControllerTest.ac12_*`（2000 件中 1000 件を表示） |
| AC-13 | ✅ 自動 | `RegexTesterTest.ac13_*`、`RegexTesterControllerTest.ac13_*` |
| AC-14 | ✅ 自動 | `RegexTesterControllerTest.ac14_*`（`<b>` が `&lt;b&gt;` として表示される） |
| AC-15 | ✅ 開発確認 | 正規表現テスターのコードにログ出力がないこと、ダミーの文字列を送信しても起動ログに出ないことを確認 |
| AC-16 | ✅ 自動 | `RegexTesterControllerTest.ac16_*`（英語、フランス語 → 日本語） |
| AC-17 | ⏳ PO 確認待ち | 一覧の表は Pico の `overflow-auto` で表の中だけ横スクロール。400px・768px・1280px は手動確認待ち |

## PO の受け入れ
2026-12-03 PO が受け入れた（⏳ PO 確認待ちだった項目を含む）。
