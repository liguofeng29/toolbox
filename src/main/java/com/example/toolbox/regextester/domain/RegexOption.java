package com.example.toolbox.regextester.domain;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** 正規表現のオプション。 */
public enum RegexOption {
  /** 大文字と小文字を区別しない（日本語の全角英字なども含めるため UNICODE_CASE も付ける）。 */
  CASE_INSENSITIVE(Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
  /** 複数行モード: {@code ^}・{@code $} が各行の先頭・末尾に一致する。 */
  MULTILINE(Pattern.MULTILINE),
  /** {@code .} を改行にも一致させる。 */
  DOTALL(Pattern.DOTALL);

  private final int javaFlags;

  RegexOption(int javaFlags) {
    this.javaFlags = javaFlags;
  }

  /** 画面から送られた値（列挙子の名前）のうち、知っているものだけをオプションにする。 */
  public static Set<RegexOption> fromFormValues(Collection<String> formValues) {
    Set<RegexOption> options =
        Arrays.stream(values())
            .filter(option -> formValues.contains(option.name()))
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(RegexOption.class)));
    return Set.copyOf(options);
  }

  /** {@link Pattern#compile(String, int)} に渡すフラグ。 */
  static int javaFlagsOf(Set<RegexOption> options) {
    return options.stream().mapToInt(option -> option.javaFlags).reduce(0, (a, b) -> a | b);
  }
}
