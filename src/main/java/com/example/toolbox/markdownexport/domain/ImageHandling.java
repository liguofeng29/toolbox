package com.example.toolbox.markdownexport.domain;

/** Markdown の画像（{@code ![代替テキスト](URL)}）をどう出すか。 */
public enum ImageHandling {
  /** {@code <img>} で、元の URL のまま出す（開いた人のブラウザが読み込む）。 */
  KEEP_IMAGE,
  /** 画像は出さず、代替テキストだけを出す。 */
  ALT_TEXT_ONLY
}
