package com.example.toolbox.portal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.toolbox.portal.application.PortalConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** ホーム画面の受け入れ条件（doc/features/portal/spec.md、year-calendar/spec.md AC-01）。 */
@WebMvcTest(HomeController.class)
@Import(PortalConfiguration.class)
class HomeControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void ac01_homeLinksToYearCalendar() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("href=\"/tools/year-calendar\"")))
        .andExpect(content().string(containsString("年間カレンダー")));
  }

  /** doc/features/json-formatter/spec.md AC-01 */
  @Test
  void ac01_homeLinksToJsonFormatter() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(content().string(containsString("href=\"/tools/json-formatter\"")))
        .andExpect(content().string(containsString("JSON 整形")));
  }

  /** doc/features/qr-code/spec.md AC-01。portal v1.4 から「画像」の下に並ぶ。 */
  @Test
  void ac01_homeLinksToQrCodeUnderImage() throws Exception {
    String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();

    assertThat(html).contains("href=\"/tools/qr-code\"").contains("<h3>QR コード生成</h3>");
    assertThat(html.indexOf("/tools/qr-code"))
        .isGreaterThan(html.indexOf("<h2>画像</h2>"))
        .isLessThan(html.indexOf("<h2>開発者向け</h2>"));
  }

  /** doc/features/yaml-json/spec.md AC-01 */
  @Test
  void ac01_homeLinksToYamlJson() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(content().string(containsString("href=\"/tools/yaml-json\"")))
        .andExpect(content().string(containsString("YAML ⇔ JSON 変換")));
  }

  /** doc/features/regex-tester/spec.md AC-01 */
  @Test
  void ac01_homeLinksToRegexTester() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(content().string(containsString("href=\"/tools/regex-tester\"")))
        .andExpect(content().string(containsString("正規表現テスター")));
  }

  /** doc/features/timer/spec.md AC-01: 「日付・暦」の下に並ぶ。 */
  @Test
  void ac01_homeLinksToTimerUnderDateAndCalendar() throws Exception {
    String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();

    assertThat(html).contains("href=\"/tools/timer\"").contains("<h3>タイマー</h3>");
    assertThat(html.indexOf("/tools/timer"))
        .isGreaterThan(html.indexOf("<h2>日付・暦</h2>"))
        .isLessThan(html.indexOf("<h2>開発者向け</h2>"));
  }

  /** doc/features/markdown-export/spec.md AC-01: 「文章」の下に並ぶ。 */
  @Test
  void ac01_homeLinksToMarkdownExportUnderText() throws Exception {
    String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();

    assertThat(html).contains("href=\"/tools/markdown-export\"").contains("<h3>Markdown の変換</h3>");
    assertThat(html.indexOf("/tools/markdown-export"))
        .isGreaterThan(html.indexOf("<h2>文章</h2>"))
        .isLessThan(html.indexOf("<h2>開発者向け</h2>"));
  }

  @Test
  void acP03_homeHasNoToolListHeading() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(content().string(not(containsString("ツール一覧"))))
        .andExpect(content().string(containsString("class=\"tool-card\"")));
  }

  /** v1.2: カテゴリの見出しの下に、そのカテゴリのツールだけが並ぶ（v1.3 で「文章」、v1.4 で「画像」が加わった）。 */
  @Test
  void acP11_toolsAreShownUnderCategoryHeadings() throws Exception {
    String html =
        mockMvc
            .perform(get("/"))
            .andReturn()
            .getResponse()
            .getContentAsString()
            .replaceAll("\\s+", " ");

    assertThat(html)
        .containsPattern(
            "<h2>日付・暦</h2> <div class=\"tool-grid\">.*?/tools/year-calendar.*?</div> </section>"
                + " <section class=\"tool-category\"> <h2>文章</h2>"
                + " <div class=\"tool-grid\">.*?/tools/markdown-export.*?</div> </section>"
                + " <section class=\"tool-category\"> <h2>画像</h2>"
                + " <div class=\"tool-grid\">.*?/tools/qr-code.*?</div> </section>"
                + " <section class=\"tool-category\"> <h2>開発者向け</h2>")
        .doesNotContain("<h2>お金・計算</h2>");
    assertThat(html.indexOf("<h2>開発者向け</h2>"))
        .isLessThan(html.indexOf("/tools/json-formatter"))
        .isLessThan(html.indexOf("/tools/regex-tester"));
  }
}
