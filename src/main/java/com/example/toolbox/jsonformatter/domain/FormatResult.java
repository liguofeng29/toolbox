package com.example.toolbox.jsonformatter.domain;

/** 整形の結果。成功・文法の誤り・入力の不備のどれか。 */
public sealed interface FormatResult {

  /** 正しい JSON で、整形できた。 */
  record Formatted(String json) implements FormatResult {}

  /** JSON の文法に誤りがある。 */
  record Invalid(JsonSyntaxError error) implements FormatResult {}

  /** 入力が空、または長すぎるため、整形しなかった。 */
  record Rejected(InputProblem problem) implements FormatResult {}
}
