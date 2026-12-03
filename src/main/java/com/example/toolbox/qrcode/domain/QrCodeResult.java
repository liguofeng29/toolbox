package com.example.toolbox.qrcode.domain;

/** QR コード生成の結果。画像ができたか、作れなかったか。 */
public sealed interface QrCodeResult {

  record Generated(PngImage image) implements QrCodeResult {}

  record Rejected(QrProblem problem) implements QrCodeResult {}
}
