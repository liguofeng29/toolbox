package com.example.toolbox.portal.domain;

import java.util.List;

/** 提供しているツールの一覧。新しいツールは {@link #standard()} に追加する。 */
public final class ToolCatalog {

  private final List<Tool> tools;

  public ToolCatalog(List<Tool> tools) {
    this.tools = List.copyOf(tools);
  }

  public static ToolCatalog standard() {
    return new ToolCatalog(
        List.of(new Tool("年間カレンダー", "1 年分のカレンダーを祝日付きで表示・印刷", "/tools/year-calendar")));
  }

  public List<Tool> tools() {
    return tools;
  }
}
