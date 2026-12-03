package com.example.toolbox.jsonformatter.domain;

import java.util.Objects;

/**
 * JSON の文法の誤り。
 *
 * @param line 誤りのある行（1 から数える）
 * @param column 誤りのある文字の位置（1 から数える）
 * @param kind 誤りの種類
 * @param detail 説明に埋め込む値（重複したキーの名前）。なければ空文字
 * @param excerpt 誤りのある行の内容
 */
public record JsonSyntaxError(
    int line, int column, SyntaxErrorKind kind, String detail, String excerpt) {

  public JsonSyntaxError {
    Objects.requireNonNull(kind, "kind");
    Objects.requireNonNull(detail, "detail");
    Objects.requireNonNull(excerpt, "excerpt");
  }

  /** 入力全体から、誤りのある行を切り出して作る。 */
  public static JsonSyntaxError of(
      String input, int line, int column, SyntaxErrorKind kind, String detail) {
    String[] lines = input.split("\\R", -1);
    String excerpt = (line >= 1 && line <= lines.length) ? lines[line - 1] : "";
    return new JsonSyntaxError(line, column, kind, detail, excerpt);
  }

  /**
   * 抜粋の下に置き、誤りの位置を {@code ^} で指す行。
   *
   * <p>抜粋にタブがあっても位置がずれないよう、手前のタブはタブのまま残し、ほかの文字は空白にする。
   */
  public String caretLine() {
    StringBuilder caret = new StringBuilder();
    for (int i = 0; i < column - 1; i++) {
      boolean isTab = i < excerpt.length() && excerpt.charAt(i) == '\t';
      caret.append(isTab ? '\t' : ' ');
    }
    return caret.append('^').toString();
  }
}
