package com.example.toolbox.yamljson.domain;

/** 書き方の誤りの種類。画面に出す説明は、種類ごとに言語別のファイルに置く。 */
public enum ConversionErrorKind {
  /** YAML の書き方の誤り（細かい種類には分けない）。 */
  INVALID_YAML,
  /** JSON の書き方の誤り（細かい種類には分けない。詳しくは JSON 整形で調べられる）。 */
  INVALID_JSON,
  /** 同じオブジェクトの中でキーが重複している。重複したキーは {@link ConversionError#detail()} に入る。 */
  DUPLICATE_KEY,
  /** {@code ---} で区切った複数のドキュメント。 */
  MULTIPLE_DOCUMENTS
}
