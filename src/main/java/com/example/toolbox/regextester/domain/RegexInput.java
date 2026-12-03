package com.example.toolbox.regextester.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 利用者が入力した正規表現・文章・オプション。判定する前に、空でないこと・長すぎないことを確かめる。
 *
 * <p>文章は空でもよい（空の文章に一致するかを確かめたいことがあるため）。
 */
public record RegexInput(String pattern, String text, Set<RegexOption> options) {

  public static final int MAX_PATTERN_LENGTH = 1_000;
  public static final int MAX_TEXT_LENGTH = 16_384;

  public RegexInput {
    Objects.requireNonNull(pattern, "pattern");
    Objects.requireNonNull(text, "text");
    options = Set.copyOf(options);
  }

  /** 判定できない入力なら、その不備。判定してよい入力なら空。 */
  public Optional<RegexProblem> problem() {
    if (pattern.isEmpty()) {
      return Optional.of(RegexProblem.EMPTY_PATTERN);
    }
    if (pattern.length() > MAX_PATTERN_LENGTH) {
      return Optional.of(RegexProblem.PATTERN_TOO_LONG);
    }
    if (text.length() > MAX_TEXT_LENGTH) {
      return Optional.of(RegexProblem.TEXT_TOO_LONG);
    }
    return Optional.empty();
  }

  public boolean has(RegexOption option) {
    return options.contains(option);
  }
}
