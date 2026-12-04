package com.example.toolbox.markdownexport.domain;

import java.util.Objects;
import java.util.Optional;

/**
 * 出力する Markdown と、文書の名前（出力するファイル名の、拡張子を除いた部分）。
 *
 * <p>出力する前に、空でないこと・長すぎないことを確かめる。
 */
public record MarkdownSource(String documentName, String markdown) {

  public static final int MAX_LENGTH = 100_000;

  /** テキスト欄に貼り付けたときの文書の名前。 */
  public static final String PASTED_DOCUMENT_NAME = "markdown";

  public MarkdownSource {
    Objects.requireNonNull(documentName, "documentName");
    Objects.requireNonNull(markdown, "markdown");
  }

  /** テキスト欄に貼り付けた Markdown。 */
  public static MarkdownSource pasted(String markdown) {
    return new MarkdownSource(PASTED_DOCUMENT_NAME, markdown);
  }

  /** 出力できない入力なら、その不備。出力してよい入力なら空。改行も 1 文字として数える。 */
  public Optional<InputProblem> problem() {
    if (markdown.isBlank()) {
      return Optional.of(InputProblem.EMPTY);
    }
    if (markdown.codePointCount(0, markdown.length()) > MAX_LENGTH) {
      return Optional.of(InputProblem.TOO_LONG);
    }
    return Optional.empty();
  }
}
