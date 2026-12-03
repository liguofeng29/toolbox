package com.example.toolbox.regextester.domain;

import java.util.List;
import java.util.Objects;

/**
 * 1 つの一致。
 *
 * @param start 一致の開始位置（文章の先頭から 0 で数える）
 * @param end 一致の終了位置（この位置の文字は含まない）
 * @param line 開始位置の行（1 から数える）
 * @param column 開始位置の文字目（1 から数える）
 * @param text 一致した文字列（長さ 0 のこともある）
 * @param groups グループ（番号順）
 */
public record RegexMatch(
    int start, int end, int line, int column, String text, List<RegexGroup> groups) {

  public RegexMatch {
    Objects.requireNonNull(text, "text");
    groups = List.copyOf(groups);
  }

  /** 文章と開始・終了位置から、行・文字目を数えて作る。 */
  static RegexMatch of(String wholeText, int start, int end, List<RegexGroup> groups) {
    int line = 1;
    int lineStart = 0;
    for (int i = 0; i < start; i++) {
      if (wholeText.charAt(i) == '\n') {
        line++;
        lineStart = i + 1;
      }
    }
    return new RegexMatch(
        start, end, line, start - lineStart + 1, wholeText.substring(start, end), groups);
  }

  /** 長さ 0 の一致（{@code a*} が {@code b} の前に一致するなど）。強調表示はしない。 */
  public boolean isEmpty() {
    return start == end;
  }
}
