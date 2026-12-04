package com.example.toolbox.markdownexport.presentation;

import com.example.toolbox.markdownexport.application.MarkdownExportService;
import com.example.toolbox.markdownexport.domain.ExportFormat;
import com.example.toolbox.markdownexport.domain.ExportResult;
import com.example.toolbox.markdownexport.domain.ExportedFile;
import com.example.toolbox.markdownexport.domain.InputProblem;
import com.example.toolbox.markdownexport.domain.MarkdownFile;
import com.example.toolbox.markdownexport.domain.MarkdownSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import org.springframework.context.MessageSource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

/** Markdown の変換画面。言語はブラウザの言語設定で決まる（{@code Locale} 引数）。 */
@Controller
public class MarkdownExportController {

  private static final String VIEW = "tools/markdown-export";

  private final MarkdownExportService service;
  private final MessageSource messageSource;

  public MarkdownExportController(MarkdownExportService service, MessageSource messageSource) {
    this.service = service;
    this.messageSource = messageSource;
  }

  /** 出力形式は、最初は HTML を選んでおく。 */
  @GetMapping("/tools/markdown-export")
  public ModelAndView show() {
    return formPage("", ExportFormat.HTML);
  }

  /**
   * 出力できたらファイルをダウンロードさせ、入力に不備があれば画面にメッセージを出す（そのため戻り値は {@code Object}）。
   *
   * <p>ファイルを選んだときは、テキスト欄より優先する。不正な形式が送られたときは、エラーにせず HTML として扱う。
   */
  @PostMapping("/tools/markdown-export")
  public Object export(
      @RequestParam(name = "text", defaultValue = "") String text,
      @RequestParam(name = "file", required = false) MultipartFile file,
      @RequestParam(name = "format", defaultValue = "") String formatValue,
      Locale locale)
      throws IOException {
    ExportFormat format = ExportFormat.fromFormValue(formatValue).orElse(ExportFormat.HTML);
    ExportResult result =
        isChosen(file)
            ? service.export(toMarkdownFile(file), format)
            : service.export(MarkdownSource.pasted(text), format);

    return switch (result) {
      case ExportResult.Exported exported -> download(exported.file());
      case ExportResult.Rejected rejected ->
          pageWithMessage(text, format, rejected.problem(), locale);
    };
  }

  /** ファイルを選ばずに送信すると、ブラウザは名前も中身も空のファイルを送ってくる。 */
  private static boolean isChosen(MultipartFile file) {
    return file != null && !file.isEmpty();
  }

  private static MarkdownFile toMarkdownFile(MultipartFile file) throws IOException {
    return new MarkdownFile(
        Objects.requireNonNullElse(file.getOriginalFilename(), ""), file.getBytes());
  }

  /** 日本語のファイル名も正しく保存されるよう、ファイル名は UTF-8 で送る。 */
  private static ResponseEntity<byte[]> download(ExportedFile file) {
    ContentDisposition disposition =
        ContentDisposition.attachment().filename(file.fileName(), StandardCharsets.UTF_8).build();
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
        .contentType(MediaType.parseMediaType(file.contentType()))
        .body(file.content());
  }

  /** テキスト欄の入力と出力形式は残す。選んだファイルはブラウザの仕様で消えるので、選び直してもらう。 */
  private ModelAndView pageWithMessage(
      String text, ExportFormat format, InputProblem problem, Locale locale) {
    ModelAndView page = formPage(text, format);
    page.addObject(
        "message",
        messageSource.getMessage(
            "markdownexport.input." + problem.name(),
            new Object[] {MarkdownSource.MAX_LENGTH},
            locale));
    return page;
  }

  private static ModelAndView formPage(String text, ExportFormat format) {
    ModelAndView page = new ModelAndView(VIEW);
    page.addObject("text", text);
    page.addObject("format", format.name());
    page.addObject("maxLength", MarkdownSource.MAX_LENGTH);
    return page;
  }
}
