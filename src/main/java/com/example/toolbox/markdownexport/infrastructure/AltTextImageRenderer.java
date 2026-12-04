package com.example.toolbox.markdownexport.infrastructure;

import java.util.Set;
import org.commonmark.node.Image;
import org.commonmark.node.Node;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlNodeRendererContext;

/** 画像（{@code ![代替テキスト](URL)}）を、{@code <img>} ではなく代替テキストだけで出す。PDF を作るときに、外部の URL を読みに行かないため。 */
class AltTextImageRenderer implements NodeRenderer {

  private final HtmlNodeRendererContext context;

  AltTextImageRenderer(HtmlNodeRendererContext context) {
    this.context = context;
  }

  @Override
  public Set<Class<? extends Node>> getNodeTypes() {
    return Set.of(Image.class);
  }

  @Override
  public void render(Node node) {
    context.getWriter().text(PlainText.of(node));
  }
}
