package com.example.toolbox.markdownexport.application;

import com.example.toolbox.markdownexport.domain.ExportFormat;
import com.example.toolbox.markdownexport.domain.ExportResult;
import com.example.toolbox.markdownexport.domain.ExportedFile;
import com.example.toolbox.markdownexport.domain.HtmlDocument;
import com.example.toolbox.markdownexport.domain.MarkdownFile;
import com.example.toolbox.markdownexport.domain.MarkdownRenderer;
import com.example.toolbox.markdownexport.domain.MarkdownSource;
import com.example.toolbox.markdownexport.domain.PdfConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Markdown を HTML・PDF のファイルにするユースケース。
 *
 * <p>文書には社内の情報が含まれることがあるので、入力をログに出さない。ログに出すのは出力形式と文字数だけ（doc/features/markdown-export/spec.md）。
 */
@Service
public class MarkdownExportService {

  private static final Logger log = LoggerFactory.getLogger(MarkdownExportService.class);

  private final MarkdownRenderer renderer;
  private final PdfConverter pdfConverter;

  public MarkdownExportService(MarkdownRenderer renderer, PdfConverter pdfConverter) {
    this.renderer = renderer;
    this.pdfConverter = pdfConverter;
  }

  /** 画面で選んだファイルを出力する。 */
  public ExportResult export(MarkdownFile file, ExportFormat format) {
    return file.problem()
        .<ExportResult>map(ExportResult.Rejected::new)
        .orElseGet(() -> export(file.toSource(), format));
  }

  /** テキスト欄に貼り付けた Markdown を出力する（ファイルから読んだものも、ここで出力する）。 */
  public ExportResult export(MarkdownSource source, ExportFormat format) {
    return source
        .problem()
        .<ExportResult>map(ExportResult.Rejected::new)
        .orElseGet(() -> new ExportResult.Exported(createFile(source, format)));
  }

  private ExportedFile createFile(MarkdownSource source, ExportFormat format) {
    HtmlDocument html = renderer.render(source, format.imageHandling());
    byte[] content =
        switch (format) {
          case HTML -> html.toUtf8Bytes();
          case PDF -> pdfConverter.convert(html);
        };
    log.info("exported {} ({} characters)", format, source.markdown().length());
    return new ExportedFile(
        format.fileNameFor(source.documentName()), format.contentType(), content);
  }
}
