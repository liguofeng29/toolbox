# ポータル: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 2026-12-03
| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P01・AC-P02 | ✅ 自動 | `CommonLayoutTest`（ホーム・年間カレンダーの両方でヘッダー・フッター・ロゴのリンク先を確認） |
| AC-P03 | ✅ 自動 | `HomeControllerTest.acP03_*` |
| AC-P04 | ✅ 開発確認 / ⏳ PO 確認待ち | ヘッドレス Chrome でホームのフッターが最下部にあることを確認 |
| AC-P05 | ✅ 開発確認 / ⏳ PO 確認待ち | 印刷 PDF にヘッダー・フッターが出ないことを確認 |
| AC-P06 | ✅ 自動 / ✅ 開発確認 | `CommonLayoutTest`（ヘッダーに `/images/logo.png` の画像と「Toolbox」、画像が PNG で配信される）。スクリーンショットで表示を確認 |
| AC-P07 | ⏳ PO 確認待ち | 500px ではカードが 1 列で横スクロールなし。400px は手動確認待ち |

## 2026-12-03（ヘッダー・フッターの背景色、カードのホバー）
| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P08 | ✅ 開発確認 / ⏳ PO 確認待ち | ホバー時のスタイルを当てた状態のスクリーンショットで、薄い水色の背景と青い枠線になり、文字が読めることを確認。実際のカーソル操作は手動確認待ち |
| AC-P09 | ✅ 開発確認 / ⏳ PO 確認待ち | ホーム・年間カレンダーのスクリーンショットで、ヘッダーとフッターに背景色が付いていることを確認 |

## PO 受け入れ（2026-12-03）
⏳ PO 確認待ちだった項目（400px 表示・実際の操作を含む）を PO が確認し、受け入れ OK となった。

## v1.1 追加分（2026-12-03）
| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P01・AC-P10 | ✅ 自動 / ⏳ PO 確認待ち | `CommonLayoutTest.acP01_acP02_acP06_acP10_*`（ホーム・年間カレンダー・JSON 整形のフッターに免責事項）。見た目は手動確認待ち |
| AC-P05 | ✅ 開発確認 | 免責事項はフッターの中なので、印刷されない（フッターごと `no-print`） |

## PO 受け入れ（2026-12-03）
v1.1（フッターの免責事項）を PO が確認し、文言・見た目とも受け入れ OK となった。

## v1.2 追加分（2026-12-03）
`./gradlew spotlessApply build` 成功（全テスト合格）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P11 | ✅ 自動 | `ToolCatalogTest.acP11_*`（カテゴリの順、カテゴリの中は登録順、ツールのないカテゴリは出さない、今のツールの分け方）、`HomeControllerTest.acP11_*`（「日付・暦」→「開発者向け」の見出しの下にそれぞれのカード、「文章」「お金・計算」は出ない） |
| AC-P01〜AC-P03 | ✅ 自動 | 既存のテストがすべて合格（各ツールへのリンク、見出し「ツール一覧」なし） |
| AC-P12 | ⏳ PO 確認待ち | 400px・768px・1280px での見た目は手動確認待ち |

## PO 受け入れ（v1.2、2026-12-03）
⏳ PO 確認待ちだった項目（AC-P12 の 400px・768px・1280px での見た目を含む）を含め、PO が v1.2 を受け入れ OK とした。

## v1.3 追加分（2026-12-04）
`./gradlew spotlessApply build` 成功（テスト 306 件、失敗 0 件）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P13 | ✅ 自動 | `CommonLayoutTest.acP01_acP02_acP06_acP10_acP13_*`（全画面のフッターに `/licenses` へのリンク。`/licenses` 自体も対象に追加） |
| AC-P14 | ✅ 自動 | `LicensesControllerTest.acP14_pageHasHeadingDescriptionAndTwoTables` |
| AC-P15 | ✅ 自動 | `LicensesControllerTest.acP15_*`（Spring Boot・OpenHTMLtoPDF・Logback・Noto Sans JP・Pico CSS とライセンス、JUnit・DevTools がない、表の分け方と名前順） |
| AC-P16 | ✅ 自動 ＋ ✅ 開発確認 | `ThirdPartyLicenseListTest.acP16_*`（Gradle が渡す本番の jar の一覧と CSV を突き合わせる。31 プロジェクト）。一時的に CSV から ZXing を消す・使っていない行を足すと、それぞれのテストが失敗することを確かめた（確認後、CSV は元に戻した） |
| AC-P11 | ✅ 自動 | 「文章」カテゴリ（Markdown の変換）の追加に合わせて、`HomeControllerTest`・`ToolCatalogTest` を更新済み |
| AC-P17 | ✅ 開発確認 ＋ ⏳ PO 確認待ち | ヘッドレス Chrome で幅 500px・1280px を確認した。ページ全体に横スクロールは出ない。400px は PO に確認してほしい |

PO の指摘で用途の列を外した（設計書・CSV・画面・テストを更新）。`./gradlew spotlessApply build` 成功（テスト 306 件、失敗 0 件）。AC-P14 は「用途の列がない」形で `LicensesControllerTest` を更新済み。

PO の指示で、ライセンスの種類を SPDX の全文のページへのリンクにした（`OR`・`WITH` はリンクにしない）。Jakarta Annotations の表記は、SPDX の正式な形 `EPL-2.0 OR GPL-2.0-only WITH Classpath-exception-2.0` に直した。`LicenseTermTest`、`LicensesControllerTest.acP15_*` で確認。CSV に出てくる 10 種類の ID すべてで、リンク先のページが存在する（HTTP 200）ことを確かめた。`./gradlew spotlessApply build` 成功（テスト 309 件、失敗 0 件）。

## PO 受け入れ（v1.3、2026-12-04）
⏳ PO 確認待ちだった項目（AC-P17 の 400px の表示）を含め、PO が v1.3 を受け入れ OK とした。

## v1.4 追加分（2026-12-04）
`./gradlew spotlessApply build` 成功（テスト 309 件、失敗 0 件）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P11 | ✅ 自動 | `ToolCatalogTest.acP11_standardCatalogPutsEachToolInItsCategory`（カテゴリが 日付・暦 → 文章 → 画像 → 開発者向け の順、QR コード生成は「画像」）、`HomeControllerTest.acP11_toolsAreShownUnderCategoryHeadings`（「画像」の見出しの下に QR コード生成のカード）、`HomeControllerTest.ac01_homeLinksToQrCodeUnderImage` |
| AC-P01〜AC-P03・AC-P13 | ✅ 自動 | 既存のテストがすべて合格 |
| AC-P12 | ⏳ PO 確認待ち | 見た目（カテゴリが 1 つ増えた状態で、400px・768px・1280px で崩れないか）。CSS は変えていない |

## PO 受け入れ（v1.4、2026-12-04）
⏳ PO 確認待ちだった項目（AC-P12 の見た目）を含め、PO が v1.4 を受け入れ OK とした。

## v1.5 追加分（2026-12-04）
`./gradlew spotlessApply build` 成功（全テスト合格）。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P18 | ✅ 自動 ＋ ✅ 開発確認 ＋ ⏳ PO 確認待ち | `CommonLayoutTest`（全画面でロゴ画像が `width="36" height="36"`）。幅 500px・1280px のスクリーンショットで、「Toolbox」が 1.5rem で表示され、ヘッダーが崩れないことを確かめた。400px は PO に確認してほしい |
| AC-P01〜AC-P17 | ✅ 自動 | 既存のテストがすべて合格 |

## PO 受け入れ（v1.5、2026-12-04）
⏳ PO 確認待ちだった項目（AC-P18 の 400px の表示）を含め、PO が本番の画面で確かめ、v1.5 を受け入れ OK とした。

## v1.6 追加分（2026-12-04）
`./gradlew spotlessApply build` 成功（全テスト合格）。PO の指摘（4 つが縦に並んで見た目が良くない）を受けて、フッターを 3 段にまとめた後の結果。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-P19 | ✅ 自動 | `CommonLayoutTest.acP01_acP02_acP06_acP10_acP13_acP19_*`（全画面で、保存しない旨 → 免責事項 → `© 2026 Toolbox ・ サードパーティのライセンス` の順に並ぶ） |
| AC-P20 | ✅ 開発確認 ＋ ⏳ PO 確認待ち | 幅 500px・1280px のスクリーンショット（JSON 整形）で、3 段が中央にそろい、1 段目が太字・濃い色で免責事項より目立つことを確かめた。500px で免責事項を折り返しても、2 行目が 1〜2 文字だけにならない。400px は PO に確認してほしい |
| AC-P01〜AC-P18 | ✅ 自動 | 既存のテストがすべて合格 |

## PO 受け入れ（v1.6、2026-12-04）
⏳ PO 確認待ちだった項目（AC-P20 の 400px の表示）を含め、PO が v1.6 を受け入れ OK とした。
