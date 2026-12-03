package com.example.toolbox.qrcode.domain;

import java.util.Arrays;
import java.util.Optional;

/** QR コードの画像の大きさ（幅と高さ、px）。 */
public enum QrSize {
  SMALL("small", 200),
  MEDIUM("medium", 300),
  LARGE("large", 500);

  public static final QrSize DEFAULT = MEDIUM;

  private final String formValue;
  private final int pixels;

  QrSize(String formValue, int pixels) {
    this.formValue = formValue;
    this.pixels = pixels;
  }

  /** 画面から送られた値（{@code small} / {@code medium} / {@code large}）に対応する大きさ。 */
  public static Optional<QrSize> fromFormValue(String formValue) {
    return Arrays.stream(values()).filter(s -> s.formValue.equals(formValue)).findFirst();
  }

  public String formValue() {
    return formValue;
  }

  public int pixels() {
    return pixels;
  }
}
