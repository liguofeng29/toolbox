package com.example.toolbox.markdownexport.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import com.example.toolbox.markdownexport.application.MarkdownExportConfiguration;
import com.example.toolbox.markdownexport.application.MarkdownExportService;
import com.example.toolbox.shared.LocaleConfiguration;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

/** Markdown の変換画面の受け入れ条件（doc/features/markdown-export/spec.md）。 */
@WebMvcTest(MarkdownExportController.class)
@Import({MarkdownExportConfiguration.class, MarkdownExportService.class, LocaleConfiguration.class})
class MarkdownExportControllerTest {

  private static final MockMultipartFile NO_FILE =
      new MockMultipartFile("file", "", "application/octet-stream", new byte[0]);

  @Autowired private MockMvc mockMvc;

  @Test
  void ac02_initialPageShowsInputFrameFormatRadiosAndOneButton() throws Exception {
    String html =
        normalized(mockMvc.perform(get("/tools/markdown-export")).andReturn().getResponse());

    assertThat(html)
        .contains("<h1>Markdown の変換</h1>")
        .contains("enctype=\"multipart/form-data\"")
        // 入力の枠の中に、上限と優先の表示・ファイルの選択・「または」・テキスト欄がこの順に並ぶ
        .containsPattern(
            "<fieldset id=\"markdown-input\" class=\"input-frame\"> <legend>入力</legend>"
                + " <p id=\"markdown-limit\" class=\"input-limit\"><small>上限: 100,000 文字（ファイルは 1 MB まで）</small><br>"
                + " <small id=\"markdown-priority\">両方あるときは、ファイルが優先されます</small></p>"
                + " <input type=\"file\" id=\"markdown-file\" name=\"file\" accept=\".md,.markdown,.txt\"[^>]*>"
                + " <p class=\"or-separator\">または</p>"
                + " <textarea id=\"markdown-text\" name=\"text\"[^>]*placeholder=\"ここに Markdown を貼り付け\""
                + "[^>]*maxlength=\"100000\"[^>]*></textarea> </fieldset>")
        .contains("<legend>出力形式</legend>")
        .contains("<input type=\"radio\" name=\"format\" value=\"HTML\" checked=\"checked\"> HTML")
        .contains("<input type=\"radio\" name=\"format\" value=\"PDF\"> PDF")
        .contains("<button type=\"submit\" id=\"convert-button\">変換する</button>")
        .doesNotContain("<span>ファイル</span>")
        .doesNotContain("id=\"markdown-export-message\"");
    assertThat(html.split("<button", -1)).hasSize(2);
  }

  @Test
  void ac10_chosenFormatIsKeptWhenInputIsRejected() throws Exception {
    String html = normalized(perform(request("", NO_FILE, "PDF")));

    assertThat(html)
        .contains("<input type=\"radio\" name=\"format\" value=\"HTML\"> HTML")
        .contains("<input type=\"radio\" name=\"format\" value=\"PDF\" checked=\"checked\"> PDF");
  }

  @Test
  void ac03_pastedMarkdownIsDownloadedAsHtml() throws Exception {
    MockHttpServletResponse response = perform(request("# 見出し\n\n本文", NO_FILE, "HTML"));

    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentType()).isEqualTo("text/html;charset=UTF-8");
    assertThat(response.getHeader(HttpHeaders.CONTENT_DISPOSITION))
        .startsWith("attachment;")
        .contains("markdown.html");
    assertThat(response.getContentAsString(StandardCharsets.UTF_8))
        .contains("<title>見出し</title>")
        .contains("<h1>見出し</h1>");
  }

  @Test
  void ac04_pastedMarkdownIsDownloadedAsPdf() throws Exception {
    MockHttpServletResponse response = perform(request("# 見出し", NO_FILE, "PDF"));

    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getContentType()).isEqualTo("application/pdf");
    assertThat(response.getHeader(HttpHeaders.CONTENT_DISPOSITION)).contains("markdown.pdf");
    assertThat(new String(response.getContentAsByteArray(), 0, 5, StandardCharsets.US_ASCII))
        .isEqualTo("%PDF-");
  }

  @Test
  void ac07_chosenFileIsUsedInsteadOfTextAndNamesTheDownload() throws Exception {
    MockMultipartFile file = markdownFile("memo.md", "# ファイルの見出し");

    MockHttpServletResponse html = perform(request("# テキスト欄", file, "HTML"));
    MockHttpServletResponse pdf = perform(request("# テキスト欄", file, "PDF"));

    assertThat(html.getHeader(HttpHeaders.CONTENT_DISPOSITION)).contains("memo.html");
    assertThat(html.getContentAsString(StandardCharsets.UTF_8))
        .contains("ファイルの見出し")
        .doesNotContain("テキスト欄");
    assertThat(pdf.getHeader(HttpHeaders.CONTENT_DISPOSITION)).contains("memo.pdf");
  }

  @Test
  void ac07_japaneseFileNameIsSentInUtf8() throws Exception {
    MockHttpServletResponse response = perform(request("", markdownFile("議事録.md", "# a"), "HTML"));

    assertThat(response.getHeader(HttpHeaders.CONTENT_DISPOSITION))
        .contains("filename*=UTF-8''%E8%AD%B0%E4%BA%8B%E9%8C%B2.html");
  }

  @Test
  void ac10_emptyInputShowsMessageInsteadOfDownload() throws Exception {
    MockHttpServletResponse response = perform(request(" \n", NO_FILE, "HTML"));

    assertThat(response.getHeader(HttpHeaders.CONTENT_DISPOSITION)).isNull();
    assertThat(normalized(response))
        .contains(
            "<p id=\"markdown-export-message\" class=\"error-text\">Markdown を入力するか、ファイルを選んでください</p>");
  }

  @Test
  void ac10_tooLongInputShowsMessageAndKeepsText() throws Exception {
    String text = "a".repeat(100_001);

    String html = normalized(perform(request(text, NO_FILE, "PDF")));

    assertThat(html).contains("入力が長すぎます（上限 100,000 文字）").contains(">" + text + "</textarea>");
  }

  @Test
  void ac10_nonUtf8FileShowsMessageAndKeepsText() throws Exception {
    MockMultipartFile shiftJis =
        new MockMultipartFile(
            "file", "memo.md", "text/markdown", "# 日本語".getBytes(Charset.forName("Shift_JIS")));

    String html = normalized(perform(request("残す文章", shiftJis, "HTML")));

    assertThat(html).contains("ファイルを UTF-8 として読めませんでした").contains(">残す文章</textarea>");
  }

  @Test
  void ac11_englishBrowserSeesEnglishTexts() throws Exception {
    String page =
        normalized(
            mockMvc
                .perform(get("/tools/markdown-export").locale(Locale.ENGLISH))
                .andReturn()
                .getResponse());
    String message = normalized(perform(request("", NO_FILE, "HTML").locale(Locale.ENGLISH)));

    assertThat(page)
        .contains("<html lang=\"en\"")
        .contains("<h1>Markdown Converter</h1>")
        .contains("<legend>Input</legend>")
        .contains("Limit: 100,000 characters (files up to 1 MB)")
        .contains("If both are given, the file takes priority")
        .contains(">or</p>", "placeholder=\"Paste Markdown here\"")
        .contains("<legend>Output format</legend>", ">Convert</button>");
    assertThat(message).contains("Enter Markdown or choose a file");
  }

  @Test
  void ac11_otherBrowserLanguageSeesJapanese() throws Exception {
    String page =
        normalized(
            mockMvc
                .perform(get("/tools/markdown-export").locale(Locale.FRENCH))
                .andReturn()
                .getResponse());

    assertThat(page).contains("<html lang=\"ja\"").contains("<h1>Markdown の変換</h1>");
  }

  @Test
  void unknownFormatIsTreatedAsHtml() throws Exception {
    MockHttpServletResponse response = perform(request("# a", NO_FILE, "EXCEL"));

    assertThat(response.getHeader(HttpHeaders.CONTENT_DISPOSITION)).contains("markdown.html");
  }

  private MockHttpServletResponse perform(MockMultipartHttpServletRequestBuilder request)
      throws Exception {
    return mockMvc.perform(request).andReturn().getResponse();
  }

  private static MockMultipartHttpServletRequestBuilder request(
      String text, MockMultipartFile file, String format) {
    return multipart("/tools/markdown-export")
        .file(file)
        .param("text", text)
        .param("format", format);
  }

  private static MockMultipartFile markdownFile(String name, String content) {
    return new MockMultipartFile(
        "file", name, "text/markdown", content.getBytes(StandardCharsets.UTF_8));
  }

  /** Thymeleaf の出力にはテンプレートの改行が残るので、空白をそろえてから比べる。 */
  private static String normalized(MockHttpServletResponse response) throws Exception {
    return response.getContentAsString(StandardCharsets.UTF_8).replaceAll("\\s+", " ");
  }
}
