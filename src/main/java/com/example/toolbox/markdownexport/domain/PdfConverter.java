package com.example.toolbox.markdownexport.domain;

/** HTML 文書を PDF にする。 */
public interface PdfConverter {

  /** A4 縦の PDF のバイト列。外部の URL は読みに行かない。 */
  byte[] convert(HtmlDocument document);
}
