package com.example.toolbox.markdownexport.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.example.toolbox.markdownexport.domain.ImageHandling;
import com.example.toolbox.markdownexport.domain.MarkdownSource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

/** HTML 文書 → PDF（doc/features/markdown-export/spec.md AC-04〜AC-06・AC-09）。 */
class OpenHtmlToPdfConverterTest {

  private final CommonmarkMarkdownRenderer renderer =
      new CommonmarkMarkdownRenderer(CommonmarkMarkdownRendererTest.templateEngine());
  private final OpenHtmlToPdfConverter converter = new OpenHtmlToPdfConverter();

  @Test
  void ac04_ac05_pdfContainsAllTextInJapaneseWithEmbeddedFonts() throws IOException {
    try (PDDocument pdf = toPdf(CommonmarkMarkdownRendererTest.SAMPLE)) {
      String text = new PDFTextStripper().getText(pdf);

      assertThat(text)
          .contains("手順書", "日本語の段落。", "太字", "取り消し", "項目 1", "番号 1")
          .contains("品名", "りんご", "int x = 1;", "▣ 済み", "□ まだ", "引用")
          .contains("https://example.com")
          // フォントに字形がない文字は # に置き換わる
          .doesNotContain("#");
      assertThat(fontsOf(pdf.getPage(0)))
          .allSatisfy(font -> assertThat(font.isEmbedded()).isTrue())
          .extracting(PDFont::getName)
          .anySatisfy(name -> assertThat(name).endsWith("NotoSansJP-Regular"))
          .anySatisfy(name -> assertThat(name).endsWith("NotoSansJP-Bold"))
          .anySatisfy(name -> assertThat(name).endsWith("NotoSansMono-Regular"));
    }
  }

  @Test
  void ac06_longDocumentIsSplitIntoA4PortraitPages() throws IOException {
    String markdown = "段落の文章です。\n\n".repeat(300);

    try (PDDocument pdf = toPdf(markdown)) {
      assertThat(pdf.getNumberOfPages()).isGreaterThan(1);
      PDRectangle size = pdf.getPage(0).getMediaBox();
      // A4 は 210mm × 297mm（1mm = 72 / 25.4 pt）
      assertThat(size.getWidth()).isCloseTo(PDRectangle.A4.getWidth(), within(1f));
      assertThat(size.getHeight()).isCloseTo(PDRectangle.A4.getHeight(), within(1f));
    }
  }

  @Test
  void ac09_imageIsAltTextAndNotEmbedded() throws IOException {
    try (PDDocument pdf = toPdf("![構成図](https://example.com/a.png)")) {
      assertThat(new PDFTextStripper().getText(pdf)).contains("構成図");
      PDPage page = pdf.getPage(0);
      for (COSName name : page.getResources().getXObjectNames()) {
        assertThat(page.getResources().isImageXObject(name)).isFalse();
      }
    }
  }

  private PDDocument toPdf(String markdown) throws IOException {
    byte[] pdf =
        converter.convert(
            renderer.render(MarkdownSource.pasted(markdown), ImageHandling.ALT_TEXT_ONLY));
    return Loader.loadPDF(pdf);
  }

  private static List<PDFont> fontsOf(PDPage page) throws IOException {
    List<PDFont> fonts = new ArrayList<>();
    for (COSName name : page.getResources().getFontNames()) {
      fonts.add(page.getResources().getFont(name));
    }
    return fonts;
  }
}
