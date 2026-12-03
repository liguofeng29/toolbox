package com.example.toolbox.regextester.domain;

/** 判定する前に見つかった、入力の不備。 */
public enum RegexProblem {
  /** 正規表現が空。 */
  EMPTY_PATTERN,
  /** 正規表現が上限（{@link RegexInput#MAX_PATTERN_LENGTH} 文字）を超えている。 */
  PATTERN_TOO_LONG,
  /** 文章が上限（{@link RegexInput#MAX_TEXT_LENGTH} 文字）を超えている。 */
  TEXT_TOO_LONG
}
