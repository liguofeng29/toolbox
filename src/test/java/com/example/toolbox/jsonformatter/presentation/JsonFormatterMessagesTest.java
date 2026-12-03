package com.example.toolbox.jsonformatter.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.toolbox.jsonformatter.domain.InputProblem;
import com.example.toolbox.jsonformatter.domain.JsonSyntaxError;
import com.example.toolbox.jsonformatter.domain.SyntaxErrorKind;
import com.example.toolbox.shared.ErrorPosition;
import java.util.Locale;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.support.ResourceBundleMessageSource;

/** すべての誤りの種類・入力の不備に、日本語と英語の文言があること（doc/features/json-formatter/spec.md v2）。 */
class JsonFormatterMessagesTest {

  private final JsonFormatterMessages messages = new JsonFormatterMessages(messageSource());

  @ParameterizedTest
  @EnumSource(SyntaxErrorKind.class)
  void everySyntaxErrorKindHasJapaneseAndEnglishText(SyntaxErrorKind kind) {
    JsonSyntaxError error = new JsonSyntaxError(kind, "", new ErrorPosition(1, 1, ""));

    String japanese = messages.descriptionOf(error, Locale.JAPANESE);
    String english = messages.descriptionOf(error, Locale.ENGLISH);

    assertThat(japanese).isNotBlank().isNotEqualTo(english);
    assertThat(english).isNotBlank().doesNotContainPattern("[ぁ-んァ-ヶ一-龠]");
  }

  @ParameterizedTest
  @EnumSource(InputProblem.class)
  void everyInputProblemHasJapaneseAndEnglishText(InputProblem problem) {
    assertThat(messages.messageOf(problem, Locale.JAPANESE))
        .isNotEqualTo(messages.messageOf(problem, Locale.ENGLISH));
  }

  @ParameterizedTest
  @ValueSource(ints = {3, 16_384})
  void lineAndColumnHaveNoThousandsSeparator(int line) {
    JsonSyntaxError error =
        new JsonSyntaxError(SyntaxErrorKind.UNKNOWN, "", new ErrorPosition(line, 17, ""));

    assertThat(messages.locationOf(error, Locale.JAPANESE)).isEqualTo(line + " 行目 17 文字目");
    assertThat(messages.locationOf(error, Locale.ENGLISH))
        .isEqualTo("Line " + line + ", column 17");
  }

  /** アプリと同じ設定（UTF-8、対応していない言語は messages.properties）。 */
  private static ResourceBundleMessageSource messageSource() {
    ResourceBundleMessageSource source = new ResourceBundleMessageSource();
    source.setBasename("messages");
    source.setDefaultEncoding("UTF-8");
    source.setFallbackToSystemLocale(false);
    return source;
  }
}
