package com.example.toolbox.markdownexport.domain;

/** Markdown を、1 つのファイルで完結する HTML 文書にする。 */
public interface MarkdownRenderer {

  /**
   * Markdown に直接書いた HTML タグは解釈せず、文字としてそのまま出す（出力した HTML を開いたときに、スクリプトが動かないようにするため）。
   *
   * @param images 画像をどう出すか
   */
  HtmlDocument render(MarkdownSource source, ImageHandling images);
}
