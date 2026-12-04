package com.example.toolbox.portal.domain;

/** ツールのカテゴリ。ホーム画面ではこの順に並べる（doc/backlog.md のカテゴリと同じ）。 */
public enum ToolCategory {
  DATE_AND_CALENDAR("日付・暦"),
  TEXT("文章"),
  MONEY_AND_CALCULATION("お金・計算"),
  IMAGE("画像"),
  DEVELOPER("開発者向け");

  private final String label;

  ToolCategory(String label) {
    this.label = label;
  }

  /** ホーム画面に出す見出し。 */
  public String label() {
    return label;
  }
}
