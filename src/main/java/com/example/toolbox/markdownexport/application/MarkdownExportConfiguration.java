package com.example.toolbox.markdownexport.application;

import com.example.toolbox.markdownexport.domain.MarkdownRenderer;
import com.example.toolbox.markdownexport.domain.PdfConverter;
import com.example.toolbox.markdownexport.infrastructure.CommonmarkMarkdownRenderer;
import com.example.toolbox.markdownexport.infrastructure.OpenHtmlToPdfConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.ITemplateEngine;

/** Markdown の変換機能の Bean を登録する。 */
@Configuration
public class MarkdownExportConfiguration {

  @Bean
  public MarkdownRenderer markdownRenderer(ITemplateEngine templateEngine) {
    return new CommonmarkMarkdownRenderer(templateEngine);
  }

  @Bean
  public PdfConverter pdfConverter() {
    return new OpenHtmlToPdfConverter();
  }
}
