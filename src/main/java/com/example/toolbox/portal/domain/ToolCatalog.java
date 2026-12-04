package com.example.toolbox.portal.domain;

import java.util.Arrays;
import java.util.List;

/** 提供しているツールの一覧。新しいツールは {@link #standard()} に追加する。 */
public final class ToolCatalog {

  private final List<Tool> tools;

  public ToolCatalog(List<Tool> tools) {
    this.tools = List.copyOf(tools);
  }

  public static ToolCatalog standard() {
    return new ToolCatalog(
        List.of(
            new Tool(
                ToolCategory.DATE_AND_CALENDAR,
                "年間カレンダー",
                "1 年分のカレンダーを祝日付きで表示・印刷",
                "/tools/year-calendar"),
            new Tool(
                ToolCategory.DATE_AND_CALENDAR,
                "タイマー",
                "カウントダウンのタイマーと、ラップ付きのストップウォッチ",
                "/tools/timer"),
            new Tool(
                ToolCategory.TEXT,
                "Markdown の変換",
                "Markdown を HTML・PDF に変換してダウンロードする",
                "/tools/markdown-export"),
            new Tool(
                ToolCategory.DEVELOPER,
                "JSON 整形",
                "JSON を見やすく整形し、誤りの場所を示す",
                "/tools/json-formatter"),
            new Tool(
                ToolCategory.DEVELOPER,
                "QR コード生成",
                "URL や文章から QR コードを作り、PNG で保存する",
                "/tools/qr-code"),
            new Tool(
                ToolCategory.DEVELOPER,
                "YAML ⇔ JSON 変換",
                "YAML と JSON を相互に変換する",
                "/tools/yaml-json"),
            new Tool(
                ToolCategory.DEVELOPER, "正規表現テスター", "正規表現の一致とグループを確かめる", "/tools/regex-tester")));
  }

  public List<Tool> tools() {
    return tools;
  }

  /** カテゴリごとにまとめたツール。カテゴリは {@link ToolCategory} の順、カテゴリの中は登録した順。ツールがないカテゴリは含めない。 */
  public List<ToolGroup> groupedByCategory() {
    return Arrays.stream(ToolCategory.values())
        .map(category -> new ToolGroup(category, toolsIn(category)))
        .filter(group -> !group.tools().isEmpty())
        .toList();
  }

  private List<Tool> toolsIn(ToolCategory category) {
    return tools.stream().filter(tool -> tool.category() == category).toList();
  }
}
