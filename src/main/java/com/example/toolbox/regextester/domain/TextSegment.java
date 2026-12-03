package com.example.toolbox.regextester.domain;

import java.util.Objects;

/**
 * 強調表示のための、文章の区切り。
 *
 * @param text 区切りの文字列
 * @param matched 正規表現に一致した部分か
 */
public record TextSegment(String text, boolean matched) {

  public TextSegment {
    Objects.requireNonNull(text, "text");
  }
}
