package com.example.toolbox.markdownexport.infrastructure;

import com.example.toolbox.markdownexport.domain.HtmlDocument;
import com.example.toolbox.markdownexport.domain.ImageHandling;
import com.example.toolbox.markdownexport.domain.MarkdownRenderer;
import com.example.toolbox.markdownexport.domain.MarkdownSource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.commonmark.Extension;
import org.commonmark.ext.autolink.AutolinkExtension;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.ext.task.list.items.TaskListItemsExtension;
import org.commonmark.node.Heading;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

/**
 * {@link MarkdownRenderer} の実装。commonmark-java で Markdown を HTML にし、Thymeleaf の型紙（{@code
 * templates/markdown-export/document.html}）に入れて、1 つのファイルで完結する HTML 文書にする。
 */
public class CommonmarkMarkdownRenderer implements MarkdownRenderer {

  private static final String DOCUMENT_TEMPLATE = "markdown-export/document";

  /** GitHub で使われる拡張（表・取り消し線・タスクリスト・URL の自動リンク）。 */
  private static final List<Extension> EXTENSIONS =
      List.of(
          TablesExtension.create(),
          StrikethroughExtension.create(),
          TaskListItemsExtension.create(),
          AutolinkExtension.create());

  private final Parser parser = Parser.builder().extensions(EXTENSIONS).build();
  private final ITemplateEngine templateEngine;

  public CommonmarkMarkdownRenderer(ITemplateEngine templateEngine) {
    this.templateEngine = Objects.requireNonNull(templateEngine, "templateEngine");
  }

  @Override
  public HtmlDocument render(MarkdownSource source, ImageHandling images) {
    Node markdown = parser.parse(source.markdown());

    Context context = new Context();
    context.setVariable("title", firstHeadingText(markdown).orElse(source.documentName()));
    context.setVariable("body", bodyHtml(markdown, images));
    return new HtmlDocument(templateEngine.process(DOCUMENT_TEMPLATE, context));
  }

  /** 文書のタイトルにする、最初の見出しの文字。 */
  private static Optional<String> firstHeadingText(Node markdown) {
    for (Node node = markdown.getFirstChild(); node != null; node = node.getNext()) {
      if (node instanceof Heading heading) {
        String text = PlainText.of(heading).strip();
        if (!text.isEmpty()) {
          return Optional.of(text);
        }
      }
    }
    return Optional.empty();
  }

  /** 独自の描き方（タスクリスト・画像）は、拡張より先に登録する。commonmark-java では、同じ要素に描き方が複数あると、先に登録したものが使われるため。 */
  private static String bodyHtml(Node markdown, ImageHandling images) {
    HtmlRenderer.Builder builder =
        HtmlRenderer.builder()
            .escapeHtml(true)
            .sanitizeUrls(true)
            .nodeRendererFactory(TaskListMarkerRenderer::new);
    if (images == ImageHandling.ALT_TEXT_ONLY) {
      builder.nodeRendererFactory(AltTextImageRenderer::new);
    }
    return builder.extensions(EXTENSIONS).build().render(markdown);
  }
}
