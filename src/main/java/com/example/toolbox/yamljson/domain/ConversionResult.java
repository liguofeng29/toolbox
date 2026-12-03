package com.example.toolbox.yamljson.domain;

/** 変換の結果。変換できた・書き方の誤り・入力の不備のどれか。 */
public sealed interface ConversionResult {

  /** 変換できた。 */
  record Converted(String text) implements ConversionResult {}

  /** 入力の書き方に誤りがある。 */
  record Invalid(ConversionError error) implements ConversionResult {}

  /** 入力が空、または長すぎるため、変換しなかった。 */
  record Rejected(InputProblem problem) implements ConversionResult {}
}
