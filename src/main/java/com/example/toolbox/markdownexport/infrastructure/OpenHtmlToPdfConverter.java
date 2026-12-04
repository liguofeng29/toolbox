package com.example.toolbox.markdownexport.infrastructure;

import com.example.toolbox.markdownexport.domain.HtmlDocument;
import com.example.toolbox.markdownexport.domain.PdfConverter;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle;
import com.openhtmltopdf.outputdevice.helper.ExternalResourceControlPriority;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * {@link PdfConverter} の実装。OpenHTMLtoPDF で、HTML 文書を PDF にする。
 *
 * <p>日本語が文字化けしないよう、同梱のフォント（{@code src/main/resources/fonts/}）を埋め込む。フォント名は HTML 文書の CSS（{@code
 * templates/markdown-export/document.html}）と合わせる。
 */
public class OpenHtmlToPdfConverter implements PdfConverter {

  private static final List<BundledFont> FONTS =
      List.of(
          new BundledFont("fonts/NotoSansJP-Regular.ttf", "Noto Sans JP", 400),
          new BundledFont("fonts/NotoSansJP-Bold.ttf", "Noto Sans JP", 700),
          new BundledFont("fonts/NotoSansMono-Regular.ttf", "Noto Sans Mono", 400));

  @Override
  public byte[] convert(HtmlDocument document) {
    ByteArrayOutputStream pdf = new ByteArrayOutputStream();
    PdfRendererBuilder builder = new PdfRendererBuilder();
    FONTS.forEach(font -> font.registerTo(builder));
    denyExternalResources(builder);
    builder.withHtmlContent(document.html(), null);
    builder.toStream(pdf);
    try {
      builder.run();
    } catch (IOException e) {
      throw new UncheckedIOException("failed to create PDF", e);
    }
    return pdf.toByteArray();
  }

  /** 画像・CSS などを外部から読み込まない。サーバーから任意の場所へアクセスできてしまうため。 */
  private static void denyExternalResources(PdfRendererBuilder builder) {
    builder.useExternalResourceAccessControl(
        (uri, type) -> false, ExternalResourceControlPriority.RUN_BEFORE_RESOLVING_URI);
    builder.useExternalResourceAccessControl(
        (uri, type) -> false, ExternalResourceControlPriority.RUN_AFTER_RESOLVING_URI);
  }

  /** 同梱のフォント。使う文字だけを PDF に埋め込む（サブセット化）。 */
  private record BundledFont(String resourcePath, String family, int weight) {

    void registerTo(PdfRendererBuilder builder) {
      builder.useFont(this::open, family, weight, FontStyle.NORMAL, true);
    }

    private InputStream open() {
      InputStream font =
          OpenHtmlToPdfConverter.class.getClassLoader().getResourceAsStream(resourcePath);
      if (font == null) {
        throw new IllegalStateException("bundled font not found: " + resourcePath);
      }
      return font;
    }
  }
}
