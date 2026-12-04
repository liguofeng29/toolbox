package com.example.toolbox.markdownexport.domain;

import java.util.Arrays;
import java.util.Optional;

/** 出力形式。 */
public enum ExportFormat {
  HTML("html", "text/html;charset=UTF-8", ImageHandling.KEEP_IMAGE),
  /** サーバーから外部の URL を読みに行かないよう、画像は代替テキストにする。 */
  PDF("pdf", "application/pdf", ImageHandling.ALT_TEXT_ONLY);

  private final String extension;
  private final String contentType;
  private final ImageHandling imageHandling;

  ExportFormat(String extension, String contentType, ImageHandling imageHandling) {
    this.extension = extension;
    this.contentType = contentType;
    this.imageHandling = imageHandling;
  }

  /** 画面から送られた値（列挙子の名前）に対応する形式。 */
  public static Optional<ExportFormat> fromFormValue(String formValue) {
    return Arrays.stream(values()).filter(f -> f.name().equals(formValue)).findFirst();
  }

  /** 出力するファイルの名前（{@code memo} → {@code memo.pdf}）。 */
  public String fileNameFor(String documentName) {
    return documentName + "." + extension;
  }

  public String contentType() {
    return contentType;
  }

  public ImageHandling imageHandling() {
    return imageHandling;
  }
}
