package com.example.toolbox.jsonformatter.domain;

/** JSON の文法の誤りの種類。画面に出す説明は、種類ごとに言語別のファイルに置く。 */
public enum SyntaxErrorKind {
  EXPECTED_COMMA_OR_OBJECT_END,
  EXPECTED_COMMA_OR_ARRAY_END,
  EXPECTED_COLON,
  EXPECTED_PROPERTY_NAME,
  EXPECTED_VALUE,
  COMMENT_NOT_ALLOWED,
  SINGLE_QUOTE_NOT_ALLOWED,
  UNRECOGNIZED_TOKEN,
  LEADING_ZERO,
  INVALID_NUMBER,
  CONTROL_CHARACTER_IN_STRING,
  INVALID_ESCAPE,
  MISMATCHED_BRACKET,
  UNEXPECTED_END,
  /** 同じオブジェクトの中でキーが重複している。重複したキーは {@link JsonSyntaxError#detail()} に入る。 */
  DUPLICATE_KEY,
  TRAILING_CONTENT,
  /** 上のどれにも当てはまらない誤り。 */
  UNKNOWN
}
