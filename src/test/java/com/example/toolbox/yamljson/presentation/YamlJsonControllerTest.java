package com.example.toolbox.yamljson.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.toolbox.shared.LocaleConfiguration;
import com.example.toolbox.yamljson.application.YamlJsonConfiguration;
import com.example.toolbox.yamljson.application.YamlJsonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** YAML ⇔ JSON 変換画面の受け入れ条件（doc/features/yaml-json/spec.md）。 */
@WebMvcTest(YamlJsonController.class)
@Import({YamlJsonConfiguration.class, YamlJsonService.class, LocaleConfiguration.class})
class YamlJsonControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void ac02_initialPageShowsEmptyFormWithTwoButtons() throws Exception {
    String html = htmlOf(get("/tools/yaml-json"));

    assertThat(html)
        .contains("<h1>YAML ⇔ JSON 変換</h1>")
        .containsPattern("<textarea id=\"yaml-json-input\" name=\"text\"[^>]*maxlength=\"16384\"")
        .contains("name=\"direction\" value=\"YAML_TO_JSON\"")
        .contains("name=\"direction\" value=\"JSON_TO_YAML\"")
        .doesNotContain("id=\"yaml-json-output\"")
        .doesNotContain("id=\"copy-button\"");
  }

  @Test
  void ac03_yamlToJsonShowsResultAndKeepsInput() throws Exception {
    String html = htmlOf(convert("a: 1\n", "YAML_TO_JSON"));

    assertThat(html)
        .contains(">a: 1\n</textarea>")
        .contains(">{\n  &quot;a&quot;: 1\n}</textarea>")
        .doesNotContain("class=\"error-text\"");
  }

  @Test
  void ac04_jsonToYamlShowsResult() throws Exception {
    assertThat(htmlOf(convert("{\"a\":[1,2]}", "JSON_TO_YAML")))
        .contains(">a:\n  - 1\n  - 2\n</textarea>");
  }

  @Test
  void ac09_invalidYamlShowsLocationAndExcerptWithoutLink() throws Exception {
    String html = htmlOf(convert("a: 1\n  b: 2\n", "YAML_TO_JSON"));

    assertThat(html)
        .containsPattern("<strong>\\d+ 行目 \\d+ 文字目</strong>")
        .contains("YAML の書き方に誤りがあります")
        .contains("class=\"error-excerpt\"")
        .doesNotContain("id=\"yaml-json-output\"")
        .doesNotContain("id=\"json-formatter-link\"");
  }

  @Test
  void ac09_invalidJsonShowsLinkToJsonFormatter() throws Exception {
    String html = htmlOf(convert("{\n  \"a\": 1\n  \"b\": 2\n}", "JSON_TO_YAML"));

    assertThat(html)
        .contains("<strong>3 行目 3 文字目</strong>")
        .contains("JSON の書き方に誤りがあります")
        .contains("  &quot;b&quot;: 2\n  ^</pre>")
        .contains("<a id=\"json-formatter-link\" href=\"/tools/json-formatter\">");
  }

  @Test
  void ac10_duplicateKeyShowsTheKeyName() throws Exception {
    assertThat(htmlOf(convert("a: 1\na: 2\n", "YAML_TO_JSON")))
        .contains("キー &quot;a&quot; が重複しています");
  }

  @Test
  void ac11_multipleDocumentsShowMessage() throws Exception {
    assertThat(htmlOf(convert("a: 1\n---\nb: 2\n", "YAML_TO_JSON")))
        .contains("複数のドキュメント（---）には対応していません");
  }

  @Test
  void ac12_blankAndTooLongInputShowMessages() throws Exception {
    assertThat(htmlOf(convert(" \n", "YAML_TO_JSON"))).contains("入力してください");
    assertThat(htmlOf(convert("a".repeat(16_385), "YAML_TO_JSON")))
        .contains("入力が長すぎます（上限 16384 文字）");
  }

  @Test
  void ac13_copyIconIsShownOnlyWithResult() throws Exception {
    assertThat(htmlOf(convert("a: 1\n", "YAML_TO_JSON")))
        .contains("data-target=\"yaml-json-output\"")
        .contains("aria-label=\"コピー\"")
        .contains("hidden>コピーしました</span>");
    assertThat(htmlOf(convert("a: [", "YAML_TO_JSON"))).doesNotContain("id=\"copy-button\"");
  }

  @Test
  void ac15_englishBrowserShowsEnglishPage() throws Exception {
    String html =
        htmlOf(
            convert("{\"a\":1,\"a\":2}", "JSON_TO_YAML")
                .header("Accept-Language", "en-US,en;q=0.9"));

    assertThat(html)
        .contains("<html lang=\"en\"")
        .contains("<h1>YAML ⇔ JSON Converter</h1>")
        .contains("<span>Input</span>")
        .contains("<strong>Line 1, column 11</strong>")
        .contains("Duplicate key &quot;a&quot;")
        .contains("Check the JSON error in detail (JSON Formatter)");
  }

  @Test
  void ac15_otherLanguagesShowJapanesePage() throws Exception {
    assertThat(htmlOf(get("/tools/yaml-json").header("Accept-Language", "fr-FR")))
        .contains("<html lang=\"ja\"")
        .contains("<h1>YAML ⇔ JSON 変換</h1>");
  }

  @Test
  void unknownDirectionFallsBackToYamlToJson() throws Exception {
    assertThat(htmlOf(convert("a: 1\n", "SIDEWAYS")))
        .contains(">{\n  &quot;a&quot;: 1\n}</textarea>");
  }

  private static MockHttpServletRequestBuilder convert(String text, String direction) {
    return post("/tools/yaml-json").param("text", text).param("direction", direction);
  }

  private String htmlOf(MockHttpServletRequestBuilder request) throws Exception {
    return mockMvc.perform(request).andReturn().getResponse().getContentAsString();
  }
}
