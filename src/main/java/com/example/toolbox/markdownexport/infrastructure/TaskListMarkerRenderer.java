package com.example.toolbox.markdownexport.infrastructure;

import java.util.Set;
import org.commonmark.ext.task.list.items.TaskListItemMarker;
import org.commonmark.node.Node;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlNodeRendererContext;

/**
 * タスクリストの印（{@code - [x]}）を、▣ / □ の文字で出す。
 *
 * <p>拡張の標準の描き方（{@code <input type="checkbox">}）を使わないのは、PDF を作るライブラリがフォームの部品を描けず、HTML と PDF
 * で見た目がずれるため。
 */
class TaskListMarkerRenderer implements NodeRenderer {

  private final HtmlNodeRendererContext context;

  TaskListMarkerRenderer(HtmlNodeRendererContext context) {
    this.context = context;
  }

  @Override
  public Set<Class<? extends Node>> getNodeTypes() {
    return Set.of(TaskListItemMarker.class);
  }

  @Override
  public void render(Node node) {
    TaskListItemMarker marker = (TaskListItemMarker) node;
    context.getWriter().text(marker.isChecked() ? "▣ " : "□ ");
  }
}
