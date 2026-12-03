package com.example.toolbox.qrcode.domain;

import java.util.Base64;
import java.util.Objects;

/** PNG 形式の画像。 */
public record PngImage(byte[] bytes) {

  public PngImage {
    Objects.requireNonNull(bytes, "bytes");
    bytes = bytes.clone();
  }

  @Override
  public byte[] bytes() {
    return bytes.clone();
  }

  /** 画面の HTML に埋め込むための {@code data:} URL。 */
  public String toDataUrl() {
    return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
  }
}
