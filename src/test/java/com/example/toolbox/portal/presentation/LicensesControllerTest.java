package com.example.toolbox.portal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.toolbox.portal.application.PortalConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** サードパーティのライセンスの画面（doc/features/portal/spec.md v1.3 AC-P14・AC-P15）。 */
@WebMvcTest(LicensesController.class)
@Import(PortalConfiguration.class)
class LicensesControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void acP14_pageHasHeadingDescriptionAndTwoTables() throws Exception {
    String html = page();

    assertThat(html)
        .contains("<h1>サードパーティのライセンス</h1>")
        .contains("このサービスは、次のオープンソースソフトウェアを利用しています。")
        .contains("<section id=\"licenses-LIBRARY\"> <h2>ライブラリ</h2>")
        .contains("<section id=\"licenses-FONT_AND_CSS\"> <h2>フォント・CSS</h2>")
        .contains("<tr><th>名前</th><th>ライセンス</th></tr>")
        .contains("<header class=\"site-header no-print\">")
        .contains("<footer class=\"site-footer no-print\">");
  }

  @Test
  void acP15_listsComponentsWithLicenseAndLink() throws Exception {
    String html = page();

    assertThat(html)
        .contains(
            "<td><a href=\"https://spring.io/projects/spring-boot\" rel=\"noopener\">Spring Boot</a></td>"
                + " <td><code>"
                + spdx("Apache-2.0")
                + "</code></td> </tr>")
        .contains(">OpenHTMLtoPDF</a></td> <td><code>" + spdx("LGPL-2.1-or-later") + "</code></td>")
        .contains(">Noto Sans JP</a></td> <td><code>" + spdx("OFL-1.1") + "</code></td>")
        .contains(">Pico CSS</a></td> <td><code>" + spdx("MIT") + "</code></td>")
        .doesNotContain("JUnit")
        .doesNotContain("DevTools");
  }

  @Test
  void acP15_onlyLicenseIdsAreLinkedNotOperators() throws Exception {
    String html = page();

    assertThat(html)
        .contains(
            ">Logback</a></td> <td><code>"
                + spdx("EPL-2.0")
                + " OR "
                + spdx("LGPL-2.1-only")
                + "</code></td>")
        .contains(
            ">Jakarta Annotations</a></td> <td><code>"
                + spdx("EPL-2.0")
                + " OR "
                + spdx("GPL-2.0-only")
                + " WITH "
                + spdx("Classpath-exception-2.0")
                + "</code></td>");
  }

  @Test
  void acP15_fontsAndCssAreInTheirOwnTableInNameOrder() throws Exception {
    String html = page();
    int fontTable = html.indexOf("<h2>フォント・CSS</h2>");

    assertThat(html.indexOf(">Apache PDFBox<")).isLessThan(fontTable);
    assertThat(html.indexOf(">Noto Sans JP<"))
        .isGreaterThan(fontTable)
        .isLessThan(html.indexOf(">Noto Sans Mono<"));
    assertThat(html.indexOf(">Noto Sans Mono<")).isLessThan(html.indexOf(">Pico CSS<"));
  }

  /** SPDX のライセンスの全文のページへのリンク。 */
  private static String spdx(String id) {
    return "<a href=\"https://spdx.org/licenses/%s.html\" rel=\"noopener\">%s</a>"
        .formatted(id, id);
  }

  /** Thymeleaf の出力にはテンプレートの改行が残るので、空白をそろえてから比べる。 */
  private String page() throws Exception {
    return mockMvc
        .perform(get("/licenses"))
        .andReturn()
        .getResponse()
        .getContentAsString()
        .replaceAll("\\s+", " ");
  }
}
