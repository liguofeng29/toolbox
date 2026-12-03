package com.example.toolbox.jsonformatter.domain;

/** 整形する前に見つかった、入力の不備。 */
public enum InputProblem {
  /** 入力が空（空白・改行だけを含む）。 */
  EMPTY,
  /** 入力が上限（{@link JsonInput#MAX_LENGTH} 文字）を超えている。 */
  TOO_LONG
}
