package com.example.toolbox.jsonformatter.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.toolbox.jsonformatter.application.JsonFormatterConfiguration;
import com.example.toolbox.jsonformatter.application.JsonFormatterService;
import com.example.toolbox.shared.LocaleConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** JSON 整形画面の受け入れ条件（doc/features/json-formatter/spec.md）。 */
@WebMvcTest(JsonFormatterController.class)
@Import({
  JsonFormatterConfiguration.class,
  JsonFormatterService.class,
  JsonFormatterMessages.class,
  LocaleConfiguration.class
})
class JsonFormatterControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void ac02_initialPageShowsEmptyFormWithDefaultIndent() throws Exception {
    String html = htmlOf(get("/tools/json-formatter"));

    assertThat(html)
        .contains("<h1>JSON 整形</h1>")
        .containsPattern(
            "<textarea id=\"json-input\" name=\"json\"[^>]*maxlength=\"16384\"[^>]*></textarea>")
        .contains("<input type=\"radio\" name=\"indent\" value=\"4\" checked=\"checked\">")
        .contains("<input type=\"radio\" name=\"indent\" value=\"2\">")
        .contains("<input type=\"radio\" name=\"indent\" value=\"tab\">")
        .contains("id=\"format-button\"")
        .contains("id=\"compact-button\"")
        .doesNotContain("id=\"json-output\"")
        .doesNotContain("id=\"copy-button\"");
  }

  @Test
  void ac03_prettyResultIsShownWithoutMessageAndInputIsKept() throws Exception {
    String html = htmlOf(format("{\"a\":1}", "4", "PRETTY"));

    assertThat(html)
        .contains("{&quot;a&quot;:1}</textarea>")
        .contains("id=\"json-output\"")
        .contains("{\n    &quot;a&quot;: 1\n}</textarea>")
        // v1.1: 正しいときはメッセージを出さない
        .doesNotContain("正しい JSON です")
        .doesNotContain("class=\"error-text\"");
  }

  @Test
  void ac03b_selectedIndentIsUsedAndKept() throws Exception {
    String html = htmlOf(format("{\"a\":1}", "2", "PRETTY"));

    assertThat(html)
        .contains("{\n  &quot;a&quot;: 1\n}</textarea>")
        .contains("<input type=\"radio\" name=\"indent\" value=\"2\" checked=\"checked\">")
        .contains("<input type=\"radio\" name=\"indent\" value=\"4\">");
  }

  @Test
  void ac04_compactResultIsOneLine() throws Exception {
    String html = htmlOf(format("{\n  \"a\": [1, 2]\n}", "4", "COMPACT"));

    assertThat(html).contains(">{&quot;a&quot;:[1,2]}</textarea>");
  }

  @Test
  void ac05_syntaxErrorShowsLocationAndExcerptWithoutResult() throws Exception {
    String html = htmlOf(format("{\n  \"a\": 1\n  \"b\": 2\n}", "4", "PRETTY"));

    assertThat(html)
        .contains("<strong>3 行目 3 文字目</strong>")
        .contains("&quot;,&quot; または &quot;}&quot; が必要です")
        .contains("  &quot;b&quot;: 2\n  ^</pre>")
        .doesNotContain("id=\"json-output\"")
        .doesNotContain("正しい JSON です")
        // 入力欄には入力が残る
        .contains("  &quot;b&quot;: 2\n}</textarea>");
  }

  @Test
  void ac07_blankInputShowsMessage() throws Exception {
    assertThat(htmlOf(format("  \n ", "4", "PRETTY"))).contains("JSON を入力してください");
  }

  @Test
  void ac08_tooLongInputShowsMessage() throws Exception {
    String tooLong = "[" + "1,".repeat(8_200) + "1]";

    assertThat(htmlOf(format(tooLong, "4", "PRETTY"))).contains("入力が長すぎます（上限 16384 文字）");
  }

  @Test
  void ac12b_copyIconIsInResultBoxOnlyWithResult() throws Exception {
    String html = htmlOf(format("[1]", "4", "PRETTY")).replaceAll("\\s+", " ");

    // v1.1: 結果欄と同じ箱の中に、ラベル付きのアイコンのボタンとして置く
    assertThat(html)
        .containsPattern(
            "<div class=\"result-box\"> <textarea id=\"json-output\"[^>]*>.*?</textarea>"
                + " <span id=\"copy-done\"[^>]*>[^<]*</span>"
                + " <button type=\"button\" id=\"copy-button\" class=\"copy-icon\""
                + " data-target=\"json-output\"")
        // onclick に「=>」が入るので、属性の間は [^>]* ではなく .*? で読み飛ばす
        .containsPattern("id=\"copy-button\".*?aria-label=\"コピー\" title=\"コピー\"")
        .contains(
            "navigator.clipboard.writeText(document.getElementById(this.dataset.target).value)")
        .contains("<svg")
        // v1.2: コピーできたら出す「コピーしました」（最初は隠しておく）
        .contains(
            "<span id=\"copy-done\" class=\"copy-done\" role=\"status\" hidden>コピーしました</span>")
        .contains("done.hidden = false; setTimeout(() => done.hidden = true, 2000);");
    assertThat(htmlOf(format("[1", "4", "PRETTY"))).doesNotContain("id=\"copy-button\"");
  }

  @Test
  void unknownIndentFallsBackToDefault() throws Exception {
    assertThat(htmlOf(format("{\"a\":1}", "9", "PRETTY")))
        .contains("{\n    &quot;a&quot;: 1\n}</textarea>");
  }

  // --- v2: 国際化 ---------------------------------------------------------

  @Test
  void ac14_englishBrowserShowsEnglishPage() throws Exception {
    String html = htmlOf(get("/tools/json-formatter").header("Accept-Language", "en-US,en;q=0.9"));

    assertThat(html)
        .contains("<html lang=\"en\"")
        .contains("<title>JSON Formatter - Toolbox</title>")
        .contains("<h1>JSON Formatter</h1>")
        .contains("<span>Input</span>")
        .contains("<legend>Indent</legend>")
        .contains("<span>Tab</span>")
        .contains(">Format</button>")
        .contains(">Minify</button>")
        .doesNotContain("整形")
        .doesNotContain("インデント");
  }

  @Test
  void ac14_englishResultHasEnglishCopyLabels() throws Exception {
    String html = htmlOf(format("[1]", "4", "PRETTY").header("Accept-Language", "en"));

    assertThat(html)
        .contains("<label for=\"json-output\">Result</label>")
        .contains("aria-label=\"Copy\"")
        .contains(">Copied</span>");
  }

  @ParameterizedTest
  @ValueSource(strings = {"ja-JP,ja;q=0.9", "fr-FR,fr;q=0.9", ""})
  void ac15_otherLanguagesShowJapanesePage(String acceptLanguage) throws Exception {
    MockHttpServletRequestBuilder request = get("/tools/json-formatter");
    if (!acceptLanguage.isEmpty()) {
      request.header("Accept-Language", acceptLanguage);
    }

    assertThat(htmlOf(request)).contains("<html lang=\"ja\"").contains("<h1>JSON 整形</h1>");
  }

  @Test
  void ac17_syntaxErrorIsShownInEnglish() throws Exception {
    String html =
        htmlOf(
            format("{\n  \"a\": 1\n  \"b\": 2\n}", "4", "PRETTY").header("Accept-Language", "en"));

    assertThat(html)
        .contains("<strong>Line 3, column 3</strong>")
        .contains("Expected &quot;,&quot; or &quot;}&quot;");
  }

  @Test
  void ac17_duplicateKeyIsShownInEnglishWithTheKeyName() throws Exception {
    String html =
        htmlOf(format("{\"id\":1,\"id\":2}", "4", "PRETTY").header("Accept-Language", "en"));

    assertThat(html).contains("Duplicate key &quot;id&quot;");
  }

  @Test
  void ac17_inputProblemsAreShownInEnglish() throws Exception {
    String tooLong = "[" + "1,".repeat(8_200) + "1]";

    assertThat(htmlOf(format(" ", "4", "PRETTY").header("Accept-Language", "en")))
        .contains("Please enter JSON");
    assertThat(htmlOf(format(tooLong, "4", "PRETTY").header("Accept-Language", "en")))
        .contains("Input is too long (max 16384 characters)");
  }

  private static MockHttpServletRequestBuilder format(String json, String indent, String style) {
    return post("/tools/json-formatter")
        .param("json", json)
        .param("indent", indent)
        .param("style", style);
  }

  private String htmlOf(MockHttpServletRequestBuilder request) throws Exception {
    return mockMvc.perform(request).andReturn().getResponse().getContentAsString();
  }
}
