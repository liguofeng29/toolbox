package com.example.toolbox.qrcode.domain;

/** QR コードを作る。外部のライブラリを使うので、実装は infrastructure に置く。 */
public interface QrCodeGenerator {

  /**
   * QR コードの PNG を作る。文字は UTF-8、誤り訂正レベルは M、周りに余白を付ける。
   *
   * @param text 空でなく、長さが上限以内の文字列（{@link QrContent} で確かめたもの）
   * @return 作れたら {@link QrCodeResult.Generated}、QR コードに入りきらなければ {@link QrProblem#DOES_NOT_FIT}
   */
  QrCodeResult generate(String text, QrSize size);
}
