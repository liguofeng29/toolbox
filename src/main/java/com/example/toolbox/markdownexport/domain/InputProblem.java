package com.example.toolbox.markdownexport.domain;

/** 出力する前に見つかった、入力の不備。 */
public enum InputProblem {
  /** ファイルを選ばず、テキスト欄も空（空白・改行だけを含む）。 */
  EMPTY,
  /** 上限（{@link MarkdownSource#MAX_LENGTH} 文字、ファイルは {@link MarkdownFile#MAX_BYTES} バイト）を超えている。 */
  TOO_LONG,
  /** ファイルを UTF-8 として読めない。 */
  NOT_UTF8
}
