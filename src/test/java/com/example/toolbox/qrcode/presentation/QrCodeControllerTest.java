package com.example.toolbox.qrcode.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.toolbox.qrcode.QrCodeReader;
import com.example.toolbox.qrcode.application.QrCodeConfiguration;
import com.example.toolbox.qrcode.application.QrCodeService;
import com.example.toolbox.shared.LocaleConfiguration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** QR コード生成画面の受け入れ条件（doc/features/qr-code/spec.md）。 */
@WebMvcTest(QrCodeController.class)
@Import({QrCodeConfiguration.class, QrCodeService.class, LocaleConfiguration.class})
class QrCodeControllerTest {

  private static final Pattern IMAGE_SRC =
      Pattern.compile("<img id=\"qr-image\" src=\"data:image/png;base64,([^\"]+)\"");

  @Autowired private MockMvc mockMvc;

  @Test
  void ac02_initialPageShowsEmptyFormWithMediumSize() throws Exception {
    String html = htmlOf(get("/tools/qr-code"));

    assertThat(html)
        .contains("<h1>QR コード生成</h1>")
        .containsPattern("<form method=\"post\" action=\"/tools/qr-code\">")
        .containsPattern("<textarea id=\"qr-content\" name=\"content\"[^>]*maxlength=\"1000\"")
        .contains("<input type=\"radio\" name=\"size\" value=\"medium\" checked=\"checked\">")
        .contains("<input type=\"radio\" name=\"size\" value=\"small\">")
        .contains("<input type=\"radio\" name=\"size\" value=\"large\">")
        .contains("id=\"generate-button\"")
        .doesNotContain("id=\"qr-image\"")
        .doesNotContain("id=\"download-link\"");
  }

  @Test
  void ac03_generatedImageCanBeReadBackAndContentIsKept() throws Exception {
    String html = htmlOf(generate("https://example.com/", "medium"));

    assertThat(QrCodeReader.decode(imageOf(html))).isEqualTo("https://example.com/");
    assertThat(html)
        .contains(">https://example.com/</textarea>")
        // 代替テキストに内容を入れる
        .contains("alt=\"https://example.com/\"");
  }

  @Test
  void ac04_japaneseContentCanBeReadBack() throws Exception {
    String html = htmlOf(generate("こんにちは、世界", "medium"));

    assertThat(QrCodeReader.decode(imageOf(html))).isEqualTo("こんにちは、世界");
  }

  @ParameterizedTest
  @CsvSource({"small, 200", "medium, 300", "large, 500"})
  void ac05_selectedSizeIsUsedAndKept(String size, int pixels) throws Exception {
    String html = htmlOf(generate("https://example.com/", size));

    assertThat(QrCodeReader.width(imageOf(html))).isEqualTo(pixels);
    assertThat(html)
        .contains("width=\"" + pixels + "\" height=\"" + pixels + "\"")
        .contains(
            "<input type=\"radio\" name=\"size\" value=\"" + size + "\" checked=\"checked\">");
  }

  @Test
  void ac06_downloadLinkSavesTheSameImageAsQrcodePng() throws Exception {
    String html = htmlOf(generate("https://example.com/", "medium"));
    String dataUrl = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageOf(html));

    assertThat(html).containsPattern("download=\"qrcode.png\"\\s+href=\"" + Pattern.quote(dataUrl));
  }

  @Test
  void ac07_blankContentShowsMessageWithoutImage() throws Exception {
    assertThat(htmlOf(generate(" \n ", "medium")))
        .contains("内容を入力してください")
        .doesNotContain("id=\"qr-image\"");
  }

  @Test
  void ac08_tooLongContentShowsMessage() throws Exception {
    assertThat(htmlOf(generate("a".repeat(1_001), "medium"))).contains("内容が長すぎます（上限 1000 文字）");
  }

  @Test
  void ac08b_contentThatDoesNotFitShowsMessage() throws Exception {
    assertThat(htmlOf(generate("あ".repeat(900), "medium")))
        .contains("内容が多すぎて QR コードにできません。短くしてください")
        .doesNotContain("id=\"qr-image\"");
  }

  @Test
  void unknownSizeFallsBackToMedium() throws Exception {
    assertThat(QrCodeReader.width(imageOf(htmlOf(generate("x", "huge"))))).isEqualTo(300);
  }

  @Test
  void ac11_englishBrowserShowsEnglishPage() throws Exception {
    String html = htmlOf(generate("x", "medium").header("Accept-Language", "en-US,en;q=0.9"));

    assertThat(html)
        .contains("<html lang=\"en\"")
        .contains("<h1>QR Code Generator</h1>")
        .contains("<span>Content</span>")
        .contains("<legend>Size</legend>")
        .contains("<span>Medium</span>")
        .contains(">Generate</button>")
        .contains(">Download PNG</a>");
    assertThat(htmlOf(generate(" ", "medium").header("Accept-Language", "en")))
        .contains("Please enter content");
  }

  @ParameterizedTest
  @ValueSource(strings = {"ja", "fr-FR"})
  void ac12_otherLanguagesShowJapanesePage(String acceptLanguage) throws Exception {
    assertThat(htmlOf(get("/tools/qr-code").header("Accept-Language", acceptLanguage)))
        .contains("<html lang=\"ja\"")
        .contains("<h1>QR コード生成</h1>");
  }

  private static MockHttpServletRequestBuilder generate(String content, String size) {
    return post("/tools/qr-code").param("content", content).param("size", size);
  }

  private String htmlOf(MockHttpServletRequestBuilder request) throws Exception {
    return mockMvc.perform(request).andReturn().getResponse().getContentAsString();
  }

  private static byte[] imageOf(String html) {
    Matcher matcher = IMAGE_SRC.matcher(html);
    assertThat(matcher.find()).as("QR コードの画像がある").isTrue();
    return Base64.getDecoder().decode(matcher.group(1));
  }
}
