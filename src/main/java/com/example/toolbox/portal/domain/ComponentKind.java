package com.example.toolbox.portal.domain;

/** サードパーティのソフトウェアの種類。ライセンスのページでは、種類ごとに表を分ける（この順に並べる）。 */
public enum ComponentKind {
  LIBRARY("ライブラリ"),
  FONT_AND_CSS("フォント・CSS");

  private final String label;

  ComponentKind(String label) {
    this.label = label;
  }

  /** 表の見出し。 */
  public String label() {
    return label;
  }
}
