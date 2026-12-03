package com.example.toolbox.regextester.presentation;

import com.example.toolbox.regextester.application.RegexTesterService;
import com.example.toolbox.regextester.domain.RegexInput;
import com.example.toolbox.regextester.domain.RegexMatches;
import com.example.toolbox.regextester.domain.RegexOption;
import com.example.toolbox.regextester.domain.RegexTestResult;
import com.example.toolbox.regextester.domain.RegexTester;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** 正規表現テスター画面。言語はブラウザの言語設定で決まる（{@code Locale} 引数）。 */
@Controller
public class RegexTesterController {

  private static final String VIEW = "tools/regex-tester";

  private final RegexTesterService service;
  private final MessageSource messageSource;

  public RegexTesterController(RegexTesterService service, MessageSource messageSource) {
    this.service = service;
    this.messageSource = messageSource;
  }

  @GetMapping("/tools/regex-tester")
  public String show(Model model) {
    addFormAttributes(model, new RegexInput("", "", Set.of()));
    return VIEW;
  }

  @PostMapping("/tools/regex-tester")
  public String test(
      @RequestParam(name = "pattern", defaultValue = "") String pattern,
      @RequestParam(name = "text", defaultValue = "") String text,
      @RequestParam(name = "options", required = false) List<String> optionValues,
      Locale locale,
      Model model) {
    Set<RegexOption> options =
        RegexOption.fromFormValues(optionValues == null ? List.of() : optionValues);
    RegexInput input = new RegexInput(pattern, text, options);

    addFormAttributes(model, input);
    switch (service.test(input)) {
      case RegexTestResult.Tested tested ->
          addMatchAttributes(model, tested.matches(), text, locale);
      case RegexTestResult.InvalidPattern invalid -> {
        model.addAttribute("invalidPattern", invalid);
        model.addAttribute(
            "invalidPatternMessage",
            invalid
                .position()
                .map(p -> message("regex.invalid.at", locale, p.column()))
                .orElseGet(() -> message("regex.invalid", locale)));
      }
      case RegexTestResult.TimedOut timedOut ->
          model.addAttribute(
              "message", message("regex.timedOut", locale, timedOut.limit().toSeconds()));
      case RegexTestResult.Rejected rejected ->
          model.addAttribute(
              "message",
              message(
                  "regex.problem." + rejected.problem().name(),
                  locale,
                  RegexInput.MAX_PATTERN_LENGTH,
                  RegexInput.MAX_TEXT_LENGTH));
    }
    return VIEW;
  }

  private void addFormAttributes(Model model, RegexInput input) {
    model.addAttribute("input", input);
    model.addAttribute("options", RegexOption.values());
    model.addAttribute("maxPatternLength", RegexInput.MAX_PATTERN_LENGTH);
    model.addAttribute("maxTextLength", RegexInput.MAX_TEXT_LENGTH);
  }

  private void addMatchAttributes(Model model, RegexMatches matches, String text, Locale locale) {
    model.addAttribute("matches", matches);
    model.addAttribute(
        "matchCountMessage",
        matches.isEmpty()
            ? message("regex.noMatch", locale)
            : message("regex.matchCount", locale, matches.totalCount()));
    if (!matches.isEmpty()) {
      model.addAttribute("segments", matches.segmentsOf(text));
      model.addAttribute(
          "truncatedMessage",
          matches.isTruncated()
              ? message("regex.truncated", locale, RegexTester.MAX_SHOWN_MATCHES)
              : null);
    }
  }

  private String message(String code, Locale locale, Object... args) {
    return messageSource.getMessage(code, args.length == 0 ? null : args, locale);
  }
}
