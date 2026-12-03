package com.example.toolbox.qrcode.presentation;

import com.example.toolbox.qrcode.application.QrCodeService;
import com.example.toolbox.qrcode.domain.QrCodeResult;
import com.example.toolbox.qrcode.domain.QrContent;
import com.example.toolbox.qrcode.domain.QrSize;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** QR コード生成画面。言語はブラウザの言語設定で決まる（{@code Locale} 引数）。 */
@Controller
public class QrCodeController {

  private static final String VIEW = "tools/qr-code";

  private final QrCodeService service;
  private final MessageSource messageSource;

  public QrCodeController(QrCodeService service, MessageSource messageSource) {
    this.service = service;
    this.messageSource = messageSource;
  }

  @GetMapping("/tools/qr-code")
  public String show(Model model) {
    addFormAttributes(model, "", QrSize.DEFAULT);
    return VIEW;
  }

  /** 不正な大きさが送られたときは、エラーにせず既定の大きさで作る。 */
  @PostMapping("/tools/qr-code")
  public String generate(
      @RequestParam(name = "content", defaultValue = "") String content,
      @RequestParam(name = "size", defaultValue = "") String sizeValue,
      Locale locale,
      Model model) {
    QrSize size = QrSize.fromFormValue(sizeValue).orElse(QrSize.DEFAULT);

    addFormAttributes(model, content, size);
    switch (service.generate(new QrContent(content), size)) {
      case QrCodeResult.Generated generated -> {
        model.addAttribute("imageDataUrl", generated.image().toDataUrl());
        model.addAttribute("imagePixels", size.pixels());
      }
      case QrCodeResult.Rejected rejected ->
          model.addAttribute(
              "message",
              messageSource.getMessage(
                  "qr.problem." + rejected.problem().name(),
                  new Object[] {QrContent.MAX_LENGTH},
                  locale));
    }
    return VIEW;
  }

  private void addFormAttributes(Model model, String content, QrSize selectedSize) {
    model.addAttribute("content", content);
    model.addAttribute("sizes", QrSize.values());
    model.addAttribute("selectedSize", selectedSize);
    model.addAttribute("maxLength", QrContent.MAX_LENGTH);
  }
}
