package com.example.toolbox.qrcode.domain;

/** QR コードを作れなかった理由。画面に出す文言は言語別のファイルに置く。 */
public enum QrProblem {
  /** 入力が空（空白・改行だけを含む）。 */
  EMPTY,
  /** 入力が上限（{@link QrContent#MAX_LENGTH} 文字）を超えている。 */
  TOO_LONG,
  /** 上限内だが、QR コードに入りきらない（日本語が多いときなど）。 */
  DOES_NOT_FIT
}
