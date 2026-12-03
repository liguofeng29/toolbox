package com.example.toolbox.jsonformatter.presentation;

import com.example.toolbox.jsonformatter.domain.InputProblem;
import com.example.toolbox.jsonformatter.domain.JsonInput;
import com.example.toolbox.jsonformatter.domain.JsonSyntaxError;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

/** domain が返す誤りの種類を、表示している言語の文言に変える（messages*.properties）。 */
@Component
public class JsonFormatterMessages {

  private final MessageSource messageSource;

  public JsonFormatterMessages(MessageSource messageSource) {
    this.messageSource = messageSource;
  }

  /** 例: 「3 行目 17 文字目」 / "Line 3, column 17" */
  public String locationOf(JsonSyntaxError error, Locale locale) {
    return message("error.location", locale, error.position().line(), error.position().column());
  }

  /**
   * 誤りの説明。値を埋め込む説明（キーの重複）のときだけ引数を渡す。
   *
   * <p>引数を渡すと MessageFormat で解釈され、説明の中のシングルクォートや波括弧を書き換える必要が出るため。
   */
  public String descriptionOf(JsonSyntaxError error, Locale locale) {
    String code = "json.error." + error.kind().name();
    if (error.detail().isEmpty()) {
      return message(code, locale);
    }
    return message(code, locale, error.detail());
  }

  public String messageOf(InputProblem problem, Locale locale) {
    return message("json.input." + problem.name(), locale, JsonInput.MAX_LENGTH);
  }

  private String message(String code, Locale locale, Object... args) {
    return messageSource.getMessage(code, args, locale);
  }
}
