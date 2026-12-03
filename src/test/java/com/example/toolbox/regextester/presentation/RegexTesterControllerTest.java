package com.example.toolbox.regextester.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.toolbox.regextester.application.RegexTesterConfiguration;
import com.example.toolbox.regextester.application.RegexTesterService;
import com.example.toolbox.shared.LocaleConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** 正規表現テスター画面の受け入れ条件（doc/features/regex-tester/spec.md）。 */
@WebMvcTest(RegexTesterController.class)
@Import({RegexTesterConfiguration.class, RegexTesterService.class, LocaleConfiguration.class})
class RegexTesterControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void ac02_initialPageShowsEmptyForm() throws Exception {
    String html = htmlOf(get("/tools/regex-tester"));

    assertThat(html)
        .contains("<h1>正規表現テスター</h1>")
        .contains("Java の正規表現（java.util.regex）で判定します")
        .containsPattern(
            "<input type=\"text\" id=\"regex-pattern\" name=\"pattern\"[^>]*maxlength=\"1000\"")
        .contains("<input type=\"checkbox\" name=\"options\" value=\"CASE_INSENSITIVE\">")
        .contains("<input type=\"checkbox\" name=\"options\" value=\"MULTILINE\">")
        .contains("<input type=\"checkbox\" name=\"options\" value=\"DOTALL\">")
        .containsPattern("<textarea id=\"regex-text\" name=\"text\"[^>]*maxlength=\"16384\"")
        .contains("id=\"test-button\"")
        .doesNotContain("id=\"regex-result\"");
  }

  @Test
  void ac03_matchesAreHighlightedAndListed() throws Exception {
    String html = htmlOf(test("(\\d{4})-(\\d{2})", "2026-12 と 2027-01"));

    assertThat(html)
        .contains("<strong>2 件一致</strong>")
        .contains(
            "<pre id=\"regex-highlight\" class=\"regex-highlight\"><mark>2026-12</mark> と <mark>2027-01</mark></pre>")
        .contains("<td class=\"regex-position\">1 行目 1 文字目</td>")
        .contains("<td class=\"regex-position\">1 行目 11 文字目</td>")
        .contains("<code>2026-12</code>")
        .contains("<span>1:</span>")
        .contains("<code>2026</code>")
        // 入力は残る
        .contains("value=\"(\\d{4})-(\\d{2})\"")
        .contains(">2026-12 と 2027-01</textarea>");
  }

  @Test
  void ac04_namedGroupShowsName() throws Exception {
    assertThat(htmlOf(test("(?<year>\\d{4})", "2026"))).contains("<span>1 (year):</span>");
  }

  @Test
  void ac05_noMatchShowsMessageWithoutTable() throws Exception {
    assertThat(htmlOf(test("xyz", "abc")))
        .contains("<strong>一致しませんでした</strong>")
        .doesNotContain("id=\"regex-matches\"");
  }

  @Test
  void ac06_checkedOptionIsUsedAndKept() throws Exception {
    String html = htmlOf(test("abc", "ABC").param("options", "CASE_INSENSITIVE"));

    assertThat(html)
        .contains("<strong>1 件一致</strong>")
        .contains("value=\"CASE_INSENSITIVE\" checked=\"checked\"");
  }

  @Test
  void ac09_invalidPatternShowsPositionAndDetail() throws Exception {
    String html = htmlOf(test("(abc", "abc"));

    assertThat(html)
        .containsPattern("正規表現の書き方に誤りがあります（\\d+ 文字目）")
        .contains("class=\"error-excerpt\"")
        .contains("<span>詳細</span>:")
        .doesNotContain("id=\"regex-result\"");
  }

  @Test
  void ac10_slowRegexShowsTimeoutMessage() throws Exception {
    assertThat(htmlOf(test("(.*){20}x", "a".repeat(30))))
        .contains("時間がかかりすぎるため中止しました（1 秒）。正規表現を見直してください")
        .doesNotContain("id=\"regex-result\"");
  }

  @Test
  void ac11_emptyMatchIsShownAsEmpty() throws Exception {
    assertThat(htmlOf(test("a*", "baa")))
        .contains("<strong>3 件一致</strong>")
        .contains("<span>（空）</span>")
        .contains("b<mark>aa</mark></pre>");
  }

  @Test
  void ac12_manyMatchesAreTruncated() throws Exception {
    assertThat(htmlOf(test(".", "x".repeat(2_000))))
        .contains("<strong>2000 件一致</strong>")
        .contains("最初の 1000 件だけ表示しています");
  }

  @Test
  void ac13_inputProblemsShowMessages() throws Exception {
    assertThat(htmlOf(test("", "x"))).contains("正規表現を入力してください");
    assertThat(htmlOf(test("a".repeat(1_001), "x"))).contains("正規表現が長すぎます（上限 1000 文字）");
    assertThat(htmlOf(test("a", "x".repeat(16_385)))).contains("文章が長すぎます（上限 16384 文字）");
  }

  @Test
  void ac14_htmlInTextIsEscaped() throws Exception {
    assertThat(htmlOf(test("b", "<b>")))
        .contains("&lt;<mark>b</mark>&gt;</pre>")
        .doesNotContain("<b></pre>");
  }

  @Test
  void ac16_englishBrowserShowsEnglishPage() throws Exception {
    String html =
        htmlOf(
            test("(\\d{4})-(\\d{2})", "2026-12 and 2027-01")
                .header("Accept-Language", "en-US,en;q=0.9"));

    assertThat(html)
        .contains("<html lang=\"en\"")
        .contains("<h1>Regex Tester</h1>")
        .contains("<strong>2 matches</strong>")
        .contains("<td class=\"regex-position\">Line 1, column 1</td>")
        .contains("<span>Case insensitive</span>")
        .contains(">Test</button>");
  }

  @Test
  void ac16_otherLanguagesShowJapanesePage() throws Exception {
    assertThat(htmlOf(get("/tools/regex-tester").header("Accept-Language", "fr-FR")))
        .contains("<html lang=\"ja\"")
        .contains("<h1>正規表現テスター</h1>");
  }

  private static MockHttpServletRequestBuilder test(String pattern, String text) {
    return post("/tools/regex-tester").param("pattern", pattern).param("text", text);
  }

  private String htmlOf(MockHttpServletRequestBuilder request) throws Exception {
    return mockMvc.perform(request).andReturn().getResponse().getContentAsString();
  }
}
