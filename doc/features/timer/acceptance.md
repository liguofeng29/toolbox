# タイマー: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 初版（2026-12-03）
「開発確認」は、起動したアプリの画面（`/tools/timer`、日本語・英語）をヘッドレス Chrome で開き、ボタンを押す操作をスクリプトで行って、各時点の表示・ボタン・入力欄・タブの題名を記録して確かめた。時間はヘッドレス Chrome の仮想時間（`--virtual-time-budget`）で進めた。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToTimerUnderDateAndCalendar`（「日付・暦」と「開発者向け」の見出しの間にリンクがある）、`ToolCatalogTest.acP11_standardCatalogPutsCalendarInDateAndOthersInDeveloper` |
| AC-02 | ✅ 自動 | `TimerControllerTest.ac02_initialPageShowsThreeMinutesAndStartButton`、`ac02_presetButtonsForOneThreeFiveTenThirtyMinutes` |
| AC-03 | ✅ 開発確認 | ［1 分］で入力欄が 1 分 0 秒・表示が `01:00` になり、ボタンは［スタート］のまま |
| AC-04 | ✅ 開発確認 | 0 分 5 秒でスタート → `00:05`、2.1 秒後に `00:03`。ボタンは［一時停止］［リセット］、入力欄とよく使う時間は使えない |
| AC-05 | ✅ 開発確認 | 一時停止して 5 秒後も `00:03` のまま。再開の 1.1 秒後に `00:02` |
| AC-06 | ✅ 開発確認 | 動作中・一時停止中・終了のどれからリセットしても、待機中（［スタート］だけ）に戻り、表示は最後にスタートした `00:05` |
| AC-07 | ✅ 開発確認 | 0 になると `00:00`・点滅用のクラス（`timer-finished`）・「時間です」、ボタンは［リセット］だけ |
| AC-08 | ⏳ PO 確認待ち | 音はヘッドレス Chrome では聞けないため。0 分 5 秒などで試し、電子音が 1 秒ごとに鳴ること、［リセット］・「音を鳴らす」のオフで止まることを確認してほしい（60 秒で止まる処理は `timer.js` の `ALARM_MAX_MS` で開発確認） |
| AC-09 | ⏳ PO 確認待ち | 「音を鳴らす」をオフにして 0 にしたとき、音が鳴らないこと |
| AC-10 | ✅ 開発確認 | 0 分 0 秒 →「時間を設定してください」、秒 60・空欄・分 100・分 1.5 →「分は 0〜99、秒は 0〜59 で入力してください」。どれもスタートしない。入力を直すとメッセージが消える。文言は `TimerControllerTest.ac10_inputErrorMessagesArePassedToJavaScript` でも自動確認 |
| AC-11 | ✅ 開発確認 / ⏳ PO 確認待ち | 題名: 動作中 `00:03 - タイマー - Toolbox`、終了 `時間です - タイマー - Toolbox`、待機中 `タイマー - Toolbox`（開発確認）。別のタブに切り替えて戻ったときにずれていないことは、実際のブラウザで確認してほしい |
| AC-12 | ✅ 自動 / ✅ 開発確認 | 画面の文言: `TimerControllerTest.ac12_englishBrowserShowsEnglishPage`。JavaScript の文言（`Time’s up`、入力の誤り、題名 `00:03 - Timer - Toolbox`）は英語の画面で開発確認 |
| AC-13 | ✅ 自動 | `TimerControllerTest.ac13_otherLanguagesShowJapanesePage`（`ja`・`fr-FR`） |
| AC-14 | ✅ 開発確認（500px / 768px / 1280px）/ ⏳ PO 確認待ち（400px） | ヘッドレス Chrome のスクリーンショットで、横スクロールがなく、残り時間とボタンが収まることを確認。400px は開発者ツールのデバイス表示で確認してほしい |

`./gradlew spotlessApply build`: 成功（テスト 240 件、失敗 0）。

## PO の受け入れ
2026-12-03 PO が受け入れた（⏳ PO 確認待ちだった AC-08・AC-09・AC-11・AC-14 を含む）。
