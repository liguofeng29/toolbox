package com.example.toolbox.jsonformatter.presentation;

import com.example.toolbox.jsonformatter.application.JsonFormatterService;
import com.example.toolbox.jsonformatter.domain.FormatResult;
import com.example.toolbox.jsonformatter.domain.FormatStyle;
import com.example.toolbox.jsonformatter.domain.Indent;
import com.example.toolbox.jsonformatter.domain.JsonInput;
import com.example.toolbox.jsonformatter.domain.JsonSyntaxError;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** JSON 整形画面。言語はブラウザの言語設定で決まる（{@code Locale} 引数）。 */
@Controller
public class JsonFormatterController {

  private static final String VIEW = "tools/json-formatter";

  private final JsonFormatterService service;
  private final JsonFormatterMessages messages;

  public JsonFormatterController(JsonFormatterService service, JsonFormatterMessages messages) {
    this.service = service;
    this.messages = messages;
  }

  @GetMapping("/tools/json-formatter")
  public String show(Model model) {
    addFormAttributes(model, "", Indent.DEFAULT);
    return VIEW;
  }

  /** 不正なインデント・整形の仕方が送られたときは、エラーにせず既定値で整形する。 */
  @PostMapping("/tools/json-formatter")
  public String format(
      @RequestParam(name = "json", defaultValue = "") String json,
      @RequestParam(name = "indent", defaultValue = "") String indentValue,
      @RequestParam(name = "style", defaultValue = "PRETTY") String styleValue,
      Locale locale,
      Model model) {
    Indent indent = Indent.fromFormValue(indentValue).orElse(Indent.DEFAULT);
    FormatStyle style = "COMPACT".equals(styleValue) ? FormatStyle.COMPACT : FormatStyle.PRETTY;

    addFormAttributes(model, json, indent);
    addResultAttributes(model, service.format(new JsonInput(json), style, indent), locale);
    return VIEW;
  }

  private void addFormAttributes(Model model, String json, Indent selectedIndent) {
    model.addAttribute("input", json);
    model.addAttribute("indents", Indent.values());
    model.addAttribute("selectedIndent", selectedIndent);
    model.addAttribute("maxLength", JsonInput.MAX_LENGTH);
  }

  private void addResultAttributes(Model model, FormatResult result, Locale locale) {
    switch (result) {
      case FormatResult.Formatted formatted -> model.addAttribute("formatted", formatted.json());
      case FormatResult.Invalid invalid -> addSyntaxErrorAttributes(model, invalid.error(), locale);
      case FormatResult.Rejected rejected ->
          model.addAttribute("message", messages.messageOf(rejected.problem(), locale));
    }
  }

  private void addSyntaxErrorAttributes(Model model, JsonSyntaxError error, Locale locale) {
    model.addAttribute("syntaxError", error);
    model.addAttribute("errorLocation", messages.locationOf(error, locale));
    model.addAttribute("errorDescription", messages.descriptionOf(error, locale));
  }
}
