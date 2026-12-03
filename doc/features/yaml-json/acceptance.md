# YAML ⇔ JSON 変換: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 初版（2026-12-03）
`./gradlew spotlessApply build` 成功（全テスト合格）。ブラウザでの画面確認は、この環境では行えないため PO の手動確認に回す。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToYamlJson` |
| AC-02 | ✅ 自動 | `YamlJsonControllerTest.ac02_*` |
| AC-03 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac03_*`（入れ子・リスト・数値・真偽値・null・空のマップとリスト、インデント 2）、`YamlJsonControllerTest.ac03_*`（入力が残る） |
| AC-04 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac04_*`（ブロック形式、`---` なし、複数行の文字列は `|-`、数字や真偽値に見える文字列は引用符付き） |
| AC-05 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac05_*`（両方向で `1.10`・`12345678901234567890`・キーの順番） |
| AC-06 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac06_*` |
| AC-07 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac07_*`（`yes`・`on` は文字列）、`coreSchemaValuesAreRecognized`（`~`・`True`・`NULL`・空の値） |
| AC-08 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac08_*`（エイリアスの展開）、`recursiveAliasIsAnErrorInsteadOfRunningForever` |
| AC-09 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac09_*`、`YamlJsonControllerTest.ac09_*`（場所・説明・抜粋、JSON のときだけ JSON 整形へのリンク） |
| AC-10 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac10_*`（YAML・JSON とも）、`YamlJsonControllerTest.ac10_*` |
| AC-11 | ✅ 自動 | `JacksonYamlJsonConverterTest.ac11_*`、`YamlJsonControllerTest.ac11_*` |
| AC-12 | ✅ 自動 | `ConversionInputTest`、`YamlJsonControllerTest.ac12_*` |
| AC-13 | ✅ 自動 / ⏳ PO 確認待ち | `YamlJsonControllerTest.ac13_*`（JSON 整形と共通のコピーのアイコン）。実際のコピーは手動確認待ち |
| AC-14 | ✅ 開発確認 | YAML ⇔ JSON 変換のコードにログ出力がないことを確認 |
| AC-15 | ✅ 自動 | `YamlJsonControllerTest.ac15_*`（英語、フランス語 → 日本語） |
| AC-16 | ⏳ PO 確認待ち | JSON 整形と同じレイアウト（共通の CSS）。400px・768px・1280px は手動確認待ち |

### JSON 整形への影響（共通化）
誤りの場所の表示（`shared.ErrorPosition`）・コピーのアイコン（`fragments/copy-button.html`）・画面の部品の CSS を共通化した。JSON 整形の既存のテストはすべて合格（動きは変えていない）。

## PO の受け入れ
2026-12-03 PO が受け入れた（⏳ PO 確認待ちだった項目を含む）。
