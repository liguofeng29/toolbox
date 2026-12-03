package com.example.toolbox.yamljson.presentation;

import com.example.toolbox.yamljson.application.YamlJsonService;
import com.example.toolbox.yamljson.domain.ConversionDirection;
import com.example.toolbox.yamljson.domain.ConversionError;
import com.example.toolbox.yamljson.domain.ConversionInput;
import com.example.toolbox.yamljson.domain.ConversionResult;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** YAML ⇔ JSON 変換画面。言語はブラウザの言語設定で決まる（{@code Locale} 引数）。 */
@Controller
public class YamlJsonController {

  private static final String VIEW = "tools/yaml-json";

  private final YamlJsonService service;
  private final MessageSource messageSource;

  public YamlJsonController(YamlJsonService service, MessageSource messageSource) {
    this.service = service;
    this.messageSource = messageSource;
  }

  @GetMapping("/tools/yaml-json")
  public String show(Model model) {
    addFormAttributes(model, "");
    return VIEW;
  }

  /** 不正な向きが送られたときは、エラーにせず YAML → JSON として扱う。 */
  @PostMapping("/tools/yaml-json")
  public String convert(
      @RequestParam(name = "text", defaultValue = "") String text,
      @RequestParam(name = "direction", defaultValue = "") String directionValue,
      Locale locale,
      Model model) {
    ConversionDirection direction =
        ConversionDirection.fromFormValue(directionValue).orElse(ConversionDirection.YAML_TO_JSON);

    addFormAttributes(model, text);
    switch (service.convert(new ConversionInput(text), direction)) {
      case ConversionResult.Converted converted -> model.addAttribute("result", converted.text());
      case ConversionResult.Invalid invalid ->
          addErrorAttributes(model, invalid.error(), direction, locale);
      case ConversionResult.Rejected rejected ->
          model.addAttribute(
              "message",
              messageSource.getMessage(
                  "yamljson.input." + rejected.problem().name(),
                  new Object[] {ConversionInput.MAX_LENGTH},
                  locale));
    }
    return VIEW;
  }

  private void addFormAttributes(Model model, String text) {
    model.addAttribute("text", text);
    model.addAttribute("maxLength", ConversionInput.MAX_LENGTH);
  }

  private void addErrorAttributes(
      Model model, ConversionError error, ConversionDirection direction, Locale locale) {
    model.addAttribute("error", error);
    model.addAttribute(
        "errorLocation",
        messageSource.getMessage(
            "error.location",
            new Object[] {error.position().line(), error.position().column()},
            locale));
    model.addAttribute("errorDescription", descriptionOf(error, locale));
    model.addAttribute("showJsonFormatterLink", direction.readsJson());
  }

  /** 値を埋め込む説明（キーの重複）のときだけ引数を渡す（JsonFormatterMessages と同じ理由）。 */
  private String descriptionOf(ConversionError error, Locale locale) {
    String code = "yamljson.error." + error.kind().name();
    Object[] args = error.detail().isEmpty() ? null : new Object[] {error.detail()};
    return messageSource.getMessage(code, args, locale);
  }
}
