package com.example.toolbox.shared;

import java.util.Objects;

/**
 * 入力の中の誤りの場所。行・列と、その行の抜粋を持ち、誤りの位置を {@code ^} で指す行を作る。
 *
 * <p>JSON 整形・YAML ⇔ JSON 変換など、入力の誤りの場所を示すツールで共有する。
 *
 * @param line 誤りのある行（1 から数える）
 * @param column 誤りのある文字の位置（1 から数える）
 * @param excerpt 誤りのある行の内容
 */
public record ErrorPosition(int line, int column, String excerpt) {

  public ErrorPosition {
    Objects.requireNonNull(excerpt, "excerpt");
  }

  /** 入力全体から、誤りのある行を切り出して作る。 */
  public static ErrorPosition of(String input, int line, int column) {
    String[] lines = input.split("\\R", -1);
    String excerpt = (line >= 1 && line <= lines.length) ? lines[line - 1] : "";
    return new ErrorPosition(line, column, excerpt);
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
