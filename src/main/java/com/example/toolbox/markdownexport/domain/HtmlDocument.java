package com.example.toolbox.markdownexport.domain;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** 1 つのファイルで完結する HTML 文書（CSS 込み）。PDF もこの文書から作る。 */
public record HtmlDocument(String html) {

  public HtmlDocument {
    Objects.requireNonNull(html, "html");
  }

  public byte[] toUtf8Bytes() {
    return html.getBytes(StandardCharsets.UTF_8);
  }
}
