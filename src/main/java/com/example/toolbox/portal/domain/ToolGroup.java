package com.example.toolbox.portal.domain;

import java.util.List;
import java.util.Objects;

/** ホーム画面で 1 つの見出しの下に並べる、同じカテゴリのツール。 */
public record ToolGroup(ToolCategory category, List<Tool> tools) {

  public ToolGroup {
    Objects.requireNonNull(category, "category");
    tools = List.copyOf(tools);
  }
}
