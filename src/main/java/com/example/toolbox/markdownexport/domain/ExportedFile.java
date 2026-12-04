package com.example.toolbox.markdownexport.domain;

import java.util.Objects;

/** ダウンロードさせるファイル。 */
public record ExportedFile(String fileName, String contentType, byte[] content) {

  public ExportedFile {
    Objects.requireNonNull(fileName, "fileName");
    Objects.requireNonNull(contentType, "contentType");
    content = Objects.requireNonNull(content, "content").clone();
  }

  @Override
  public byte[] content() {
    return content.clone();
  }
}
