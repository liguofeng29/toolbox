package com.example.toolbox.jsonformatter.infrastructure;

import com.example.toolbox.jsonformatter.domain.SyntaxErrorKind;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Jackson のエラーメッセージ（英語）から、誤りの種類を見分ける。
 *
 * <p>Jackson のメッセージの文言で見分けるので、Jackson を更新したら {@code JacksonJsonFormatterTest} で確かめる。
 */
final class JacksonErrorKinds {

  private static final Pattern DUPLICATE_PROPERTY =
      Pattern.compile("Duplicate Object property \"(.*)\"");

  private JacksonErrorKinds() {}

  /** 重複したキーの名前。キーの重複のエラーでなければ空。 */
  static Optional<String> duplicateKeyOf(String message) {
    Matcher duplicate = DUPLICATE_PROPERTY.matcher(message);
    return duplicate.find() ? Optional.of(duplicate.group(1)) : Optional.empty();
  }

  static SyntaxErrorKind kindOf(String message) {
    if (duplicateKeyOf(message).isPresent()) {
      return SyntaxErrorKind.DUPLICATE_KEY;
    }
    if (message.contains("was expecting comma to separate Object entries")) {
      return SyntaxErrorKind.EXPECTED_COMMA_OR_OBJECT_END;
    }
    if (message.contains("was expecting comma to separate Array entries")) {
      return SyntaxErrorKind.EXPECTED_COMMA_OR_ARRAY_END;
    }
    if (message.contains("was expecting a colon")) {
      return SyntaxErrorKind.EXPECTED_COLON;
    }
    if (message.contains("maybe a (non-standard) comment")) {
      return SyntaxErrorKind.COMMENT_NOT_ALLOWED;
    }
    if (message.contains("(''' (code 39))")) {
      return SyntaxErrorKind.SINGLE_QUOTE_NOT_ALLOWED;
    }
    if (message.contains("was expecting double-quote to start property name")) {
      return SyntaxErrorKind.EXPECTED_PROPERTY_NAME;
    }
    if (message.contains("expected a valid value")) {
      return SyntaxErrorKind.EXPECTED_VALUE;
    }
    if (message.contains("Unrecognized token")) {
      return SyntaxErrorKind.UNRECOGNIZED_TOKEN;
    }
    if (message.contains("Leading zeroes not allowed")) {
      return SyntaxErrorKind.LEADING_ZERO;
    }
    if (message.contains("numeric value")) {
      return SyntaxErrorKind.INVALID_NUMBER;
    }
    if (message.contains("Illegal unquoted character")) {
      return SyntaxErrorKind.CONTROL_CHARACTER_IN_STRING;
    }
    if (message.contains("Unrecognized character escape")) {
      return SyntaxErrorKind.INVALID_ESCAPE;
    }
    if (message.contains("Unexpected close marker")) {
      return SyntaxErrorKind.MISMATCHED_BRACKET;
    }
    if (message.contains("Unexpected end-of-input")) {
      return SyntaxErrorKind.UNEXPECTED_END;
    }
    return SyntaxErrorKind.UNKNOWN;
  }
}
