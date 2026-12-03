# QR コード生成: 受け入れ確認結果

仕様と受け入れ条件は [spec.md](spec.md) を参照。

## 初版（2026-12-03）
`./gradlew spotlessApply build` 成功（全テスト合格）。生成した PNG はテストの中で ZXing で読み取り直し、元の内容に戻ることを確かめた。アプリを起動し、curl で生成・ログを確認した。ブラウザでの画面確認とスマホでの読み取りは、この環境では行えないため PO の手動確認に回す。

| ID | 結果 | 確認内容 |
|----|------|----------|
| AC-01 | ✅ 自動 | `HomeControllerTest.ac01_homeLinksToQrCode` |
| AC-02 | ✅ 自動 | `QrCodeControllerTest.ac02_*`（POST のフォーム、`maxlength="1000"`、中が選択済み、画像・ダウンロードなし） |
| AC-03 | ✅ 自動 / ⏳ PO 確認待ち | `ZxingQrCodeGeneratorTest.ac03_*`・`QrCodeControllerTest.ac03_*`（画像を読み取ると `https://example.com/`、入力が残る、代替テキストに内容）。スマホでの読み取りは手動確認待ち |
| AC-04 | ✅ 自動 / ⏳ PO 確認待ち | `ZxingQrCodeGeneratorTest.ac04_*`・`QrCodeControllerTest.ac04_*`（`こんにちは、世界` に戻る）。スマホでの読み取りは手動確認待ち |
| AC-05 | ✅ 自動 | `ZxingQrCodeGeneratorTest.ac05_*`・`QrCodeControllerTest.ac05_*`（200・300・500px、選んだ大きさが残る。1000 文字でも小で読み取れる） |
| AC-06 | ✅ 自動 / ⏳ PO 確認待ち | `QrCodeControllerTest.ac06_*`（`download="qrcode.png"` で、表示している画像と同じ PNG）。実際の保存は手動確認待ち |
| AC-07 | ✅ 自動 | `QrContentTest.ac07_*`・`QrCodeControllerTest.ac07_*` |
| AC-08 | ✅ 自動 | `QrContentTest.ac08_*`（1000 文字は可、1001 文字は不可）・`QrCodeControllerTest.ac08_*` |
| AC-08b | ✅ 自動 | `ZxingQrCodeGeneratorTest.ac08b_*`・`QrCodeControllerTest.ac08b_*`（日本語 900 文字で「QR コードにできません」） |
| AC-09 | ✅ 自動 / ✅ 開発確認 | フォームが POST（`ac02_*`）。QR コード生成のコードにログ出力がないこと、ダミーの文字列を送信しても起動ログに出ないことを確認 |
| AC-10 | ⏳ PO 確認待ち | 画像は `max-width: 100%` で画面幅に収める。400px・768px・1280px での表示は手動確認待ち |
| AC-11 | ✅ 自動 | `QrCodeControllerTest.ac11_*`（英語の文言・メッセージ、`<html lang="en">`） |
| AC-12 | ✅ 自動 | `QrCodeControllerTest.ac12_*`（日本語・フランス語で日本語表示） |

## PO の受け入れ
2026-12-03 PO が受け入れた（⏳ PO 確認待ちだった項目を含む）。
