# Markdown の変換: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 初版（2026-12-04）
`./gradlew spotlessApply build` が成功（テスト 296 件、失敗 0 件）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToMarkdownExportUnderText`、`acP11_toolsAreShownUnderCategoryHeadings`（「文章」の見出しの下にカードがある）、`ToolCatalogTest.acP11_standardCatalogPutsEachToolInItsCategory` |
| AC-02 | ✅ 自動 | `MarkdownExportControllerTest.ac02_initialPageShowsFileInputTextAreaAndTwoButtons` |
| AC-03 | ✅ 自動 | `MarkdownExportControllerTest.ac03_pastedMarkdownIsDownloadedAsHtml`、`CommonmarkMarkdownRendererTest.ac03_*`（各要素・`<style>`・外部の CSS とスクリプトなし・`<title>`） |
| AC-04 | ✅ 自動 | `MarkdownExportControllerTest.ac04_pastedMarkdownIsDownloadedAsPdf`、`OpenHtmlToPdfConverterTest.ac04_ac05_*`（PDF から文字を抜き出して確認） |
| AC-05 | ✅ 自動 ＋ ✅ 開発確認 | `OpenHtmlToPdfConverterTest.ac04_ac05_*`（日本語の文字を抜き出せる・字形がない文字の置き換え `#` がない・3 つのフォントがすべて埋め込まれている）。サンプルの PDF を画像にして、日本語・太字・表・コード・▣ / □ の見た目を確認した |
| AC-06 | ✅ 自動 | `OpenHtmlToPdfConverterTest.ac06_longDocumentIsSplitIntoA4PortraitPages`（複数ページ・A4 縦） |
| AC-07 | ✅ 自動 ＋ ✅ 開発確認 | `MarkdownExportControllerTest.ac07_*`、`MarkdownFileTest.ac07_*`。起動したアプリに UTF-8 のファイル名 `手順書.md` を送り、`filename*=UTF-8''…手順書.html` で返ることを確認した |
| AC-08 | ✅ 自動 | `CommonmarkMarkdownRendererTest.ac08_htmlTagsAreEscaped`（加えて `javascript:` のリンクを出さないことも確認） |
| AC-09 | ✅ 自動 | `CommonmarkMarkdownRendererTest.ac09_*`（HTML は `<img>`、PDF 用は代替テキスト）、`OpenHtmlToPdfConverterTest.ac09_imageIsAltTextAndNotEmbedded`。PDF を作るときは、外部の資源をすべて読まない設定にしている |
| AC-10 | ✅ 自動 ＋ ✅ 開発確認 | `MarkdownExportControllerTest.ac10_*`、`MarkdownSourceTest.ac10_*`、`MarkdownFileTest.ac10_*`。起動したアプリに 1.1 MB のファイルを送り、エラー画面ではなく「入力が長すぎます（上限 100000 文字）」が出て、テキスト欄の入力が残ることを確認した |
| AC-11 | ✅ 自動 | `MarkdownExportControllerTest.ac11_*`（英語 / それ以外の言語） |
| AC-12 | ✅ 開発確認 | テスト実行時と起動したアプリのログを確認した。出るのは `exported PDF (10 characters)` のような形式と文字数だけで、入力内容は出ていない |
| AC-13 | ⏳ PO 確認待ち | 開発側では、出力した HTML を Chrome（幅 500px・1280px）で開いて崩れないことと、PDF の 1 ページ目を画像にして確認した。PC の PDF ビューアとスマホのブラウザで開いて確認してほしい |
| AC-14 | ✅ 開発確認 ＋ ⏳ PO 確認待ち | ヘッドレス Chrome で、幅 500px・768px・1280px で横スクロールが出ず、ボタンが押せる大きさであることを確認した。400px は開発者ツールのデバイス表示で確認してほしい |

## 受け入れ前の仕様変更（2026-12-04）
PO の指摘で、名前を「Markdown の変換」にし、画面を変えた（入力を 1 つの枠にまとめる・「ファイル」ラベルをなくす・出力形式をラジオボタンにしてボタンを 1 つにする・上限を明記する）。`./gradlew spotlessApply build` が成功（テスト 297 件、失敗 0 件）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToMarkdownExportUnderText`、`ToolCatalogTest`（カードの名前が「Markdown の変換」） |
| AC-02 | ✅ 自動 ＋ ✅ 開発確認 | `MarkdownExportControllerTest.ac02_initialPageShowsInputFrameFormatRadiosAndOneButton`（枠の中に上限・ファイルの選択・「または」・テキスト欄がこの順にある、ラベル「ファイル」がない、HTML が選ばれている、ボタンが 1 つ）。幅 500px・1280px のスクリーンショットで見た目を確認した |
| AC-03〜AC-09 | ✅ 自動 | 初版と同じテスト（形式をラジオボタンの値 `format` で送る形は変わらないので、そのまま合格） |
| AC-10 | ✅ 自動 ＋ ✅ 開発確認 | 初版のテストに加え、`ac10_chosenFormatIsKeptWhenInputIsRejected`（PDF を選んで不備があったとき、PDF が選ばれたまま）。メッセージの上限の表記は「100,000 文字」になった |
| AC-11 | ✅ 自動 | `MarkdownExportControllerTest.ac11_*`（英語の新しい文言） |
| AC-12 | ✅ 開発確認 | ログに出す内容は変えていない |
| AC-13 | ⏳ PO 確認待ち | 初版と同じ |
| AC-14 | ✅ 開発確認 ＋ ⏳ PO 確認待ち | 幅 500px・1280px で横スクロールが出ないことを確認した。400px は PO に確認してほしい |

PO の指摘で、枠の中に「両方あるときは、ファイルが優先されます」を追加した。AC-02（表示の順番）と AC-11（英語の文言）のテストを更新し、`./gradlew spotlessApply build` 成功（テスト 306 件、失敗 0 件）。

## PO 受け入れ（2026-12-04）
⏳ PO 確認待ちだった項目（AC-13 の出力した HTML・PDF の見え方、AC-14 の 400px の表示）を含め、PO が受け入れ OK とした。
