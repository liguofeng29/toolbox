package com.example.toolbox.markdownexport.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.toolbox.markdownexport.domain.ImageHandling;
import com.example.toolbox.markdownexport.domain.MarkdownSource;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

/** Markdown → HTML 文書（doc/features/markdown-export/spec.md AC-03・AC-08・AC-09）。 */
class CommonmarkMarkdownRendererTest {

  static final String SAMPLE =
      """
      # 手順書

      日本語の段落。**太字**と~~取り消し~~。

      - 項目 1
      - 項目 2

      1. 番号 1

      | 品名 | 数量 |
      |------|------|
      | りんご | 3 |

      ```java
      int x = 1;
      ```

      - [x] 済み
      - [ ] まだ

      > 引用

      https://example.com
      """;

  private final CommonmarkMarkdownRenderer renderer =
      new CommonmarkMarkdownRenderer(templateEngine());

  @Test
  void ac03_rendersMarkdownElementsIntoSelfContainedDocument() {
    String html = render(SAMPLE, ImageHandling.KEEP_IMAGE);

    assertThat(html)
        .contains("<meta charset=\"utf-8\" />")
        .contains("<meta name=\"viewport\"")
        .contains("<style>")
        .contains("<h1>手順書</h1>")
        .contains("<strong>太字</strong>")
        .contains("<del>取り消し</del>")
        .contains("<ul>", "<ol>", "<blockquote>")
        .contains("<th>品名</th>", "<td>りんご</td>")
        .contains("<pre><code class=\"language-java\">int x = 1;")
        .contains("▣ 済み", "□ まだ")
        .contains("<a rel=\"nofollow\" href=\"https://example.com\">https://example.com</a>")
        .doesNotContain("<link", "<script", "<input");
  }

  @Test
  void ac03_titleIsFirstHeading() {
    assertThat(render("段落\n\n## 最初の `見出し`\n\n# 次", ImageHandling.KEEP_IMAGE))
        .contains("<title>最初の 見出し</title>");
  }

  @Test
  void ac03_titleIsDocumentNameWithoutHeading() {
    String html =
        renderer.render(new MarkdownSource("memo", "段落だけ"), ImageHandling.KEEP_IMAGE).html();

    assertThat(html).contains("<title>memo</title>");
  }

  @Test
  void ac08_htmlTagsAreEscaped() {
    String html = render("<script>alert(1)</script>\n\n段落 <b>太字</b>", ImageHandling.KEEP_IMAGE);

    assertThat(html)
        .contains("&lt;script&gt;alert(1)&lt;/script&gt;")
        .contains("&lt;b&gt;太字&lt;/b&gt;")
        .doesNotContain("<script>", "<b>");
  }

  @Test
  void javascriptLinksAreRemoved() {
    assertThat(render("[押す](javascript:alert(1))", ImageHandling.KEEP_IMAGE))
        .doesNotContain("javascript:");
  }

  @Test
  void ac09_imageIsKeptForHtml() {
    assertThat(render("![構成図](https://example.com/a.png)", ImageHandling.KEEP_IMAGE))
        .contains("<img src=\"https://example.com/a.png\" alt=\"構成図\" />");
  }

  @Test
  void ac09_imageBecomesAltTextForPdf() {
    String html = render("![構成図](https://example.com/a.png)", ImageHandling.ALT_TEXT_ONLY);

    assertThat(html).contains("<p>構成図</p>").doesNotContain("<img", "example.com");
  }

  private String render(String markdown, ImageHandling images) {
    return renderer.render(MarkdownSource.pasted(markdown), images).html();
  }

  /** アプリと同じ場所（templates/）から、HTML の型紙を読む。式の評価もアプリと同じ SpEL にする。 */
  static SpringTemplateEngine templateEngine() {
    ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
    resolver.setPrefix("templates/");
    resolver.setSuffix(".html");
    resolver.setTemplateMode(TemplateMode.HTML);
    resolver.setCharacterEncoding("UTF-8");
    SpringTemplateEngine engine = new SpringTemplateEngine();
    engine.setTemplateResolver(resolver);
    return engine;
  }
}
