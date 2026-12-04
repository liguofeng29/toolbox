package com.example.toolbox.portal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** ツールのカテゴリ分け（doc/features/portal/spec.md v1.2 AC-P11）。 */
class ToolCatalogTest {

  @Test
  void acP11_toolsAreGroupedInCategoryOrderWithoutEmptyCategories() {
    ToolCatalog catalog =
        new ToolCatalog(
            List.of(
                tool(ToolCategory.DEVELOPER, "b"),
                tool(ToolCategory.DATE_AND_CALENDAR, "a"),
                tool(ToolCategory.DEVELOPER, "c")));

    List<ToolGroup> groups = catalog.groupedByCategory();

    assertThat(groups)
        .extracting(ToolGroup::category)
        .containsExactly(ToolCategory.DATE_AND_CALENDAR, ToolCategory.DEVELOPER);
    // カテゴリの中は登録した順
    assertThat(groups.get(1).tools()).extracting(Tool::name).containsExactly("b", "c");
  }

  @Test
  void acP11_standardCatalogPutsEachToolInItsCategory() {
    List<ToolGroup> groups = ToolCatalog.standard().groupedByCategory();

    assertThat(groups)
        .extracting(ToolGroup::category)
        .containsExactly(
            ToolCategory.DATE_AND_CALENDAR,
            ToolCategory.TEXT,
            ToolCategory.IMAGE,
            ToolCategory.DEVELOPER);
    assertThat(groups.get(0).tools()).extracting(Tool::name).containsExactly("年間カレンダー", "タイマー");
    assertThat(groups.get(1).tools()).extracting(Tool::name).containsExactly("Markdown の変換");
    // v1.4: QR コード生成は「画像」
    assertThat(groups.get(2).tools()).extracting(Tool::name).containsExactly("QR コード生成");
    assertThat(groups.get(3).tools())
        .extracting(Tool::name)
        .containsExactly("JSON 整形", "YAML ⇔ JSON 変換", "正規表現テスター");
  }

  private static Tool tool(ToolCategory category, String name) {
    return new Tool(category, name, "説明", "/tools/" + name);
  }
}
