package com.example.toolbox.qrcode.domain;

import java.util.Objects;
import java.util.Optional;

/** QR コードにする内容（利用者が入力した文字列）。生成する前に、空でないこと・長すぎないことを確かめる。 */
public record QrContent(String text) {

  public static final int MAX_LENGTH = 1_000;

  public QrContent {
    Objects.requireNonNull(text, "text");
  }

  /** 生成できない入力なら、その不備。生成してよい入力なら空。 */
  public Optional<QrProblem> problem() {
    if (text.isBlank()) {
      return Optional.of(QrProblem.EMPTY);
    }
    if (text.length() > MAX_LENGTH) {
      return Optional.of(QrProblem.TOO_LONG);
    }
    return Optional.empty();
  }
}
