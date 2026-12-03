package com.example.toolbox.jsonformatter.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.toolbox.jsonformatter.domain.FormatResult;
import com.example.toolbox.jsonformatter.domain.FormatStyle;
import com.example.toolbox.jsonformatter.domain.Indent;
import com.example.toolbox.jsonformatter.domain.JsonSyntaxError;
import com.example.toolbox.jsonformatter.domain.SyntaxErrorKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 整形と文法チェック（doc/features/json-formatter/spec.md）。 */
class JacksonJsonFormatterTest {

  private final JacksonJsonFormatter formatter = new JacksonJsonFormatter();

  @Test
  void ac03_prettyWithDefaultIndentUsesFourSpaces() {
    assertThat(pretty("{\"a\":1,\"b\":[true,null]}", Indent.DEFAULT))
        .isEqualTo(
            """
            {
                "a": 1,
                "b": [
                    true,
                    null
                ]
            }\
            """);
  }

  @Test
  void ac03b_prettyWithTwoSpaces() {
    assertThat(pretty("{\"a\":{\"b\":1}}", Indent.TWO_SPACES))
        .isEqualTo(
            """
            {
              "a": {
                "b": 1
              }
            }\
            """);
  }

  @Test
  void ac03b_prettyWithTab() {
    assertThat(pretty("{\"a\":[1]}", Indent.TAB)).isEqualTo("{\n\t\"a\": [\n\t\t1\n\t]\n}");
  }

  @Test
  void ac04_compactRemovesSpacesAndLineBreaks() {
    String multiLine =
        """
        {
            "a": 1,
            "b": [ 1, 2 ],
            "c": { "d": "x y" }
        }
        """;

    assertThat(formatted(formatter.format(multiLine, FormatStyle.COMPACT, Indent.DEFAULT)))
        .isEqualTo("{\"a\":1,\"b\":[1,2],\"c\":{\"d\":\"x y\"}}");
  }

  @Test
  void emptyObjectAndArrayStayOnOneLine() {
    assertThat(pretty("{\"a\":{},\"b\":[]}", Indent.TWO_SPACES))
        .isEqualTo("{\n  \"a\": {},\n  \"b\": []\n}");
  }

  @Test
  void rootValueMayBeAScalar() {
    assertThat(pretty(" 42 ", Indent.DEFAULT)).isEqualTo("42");
  }

  @Test
  void ac05_missingCommaIsReportedWithLineAndColumn() {
    String json = "{\n  \"a\": 1,\n  \"name\": \"abc\" \"age\": 3\n}";

    JsonSyntaxError error = syntaxError(json);

    assertThat(error.position().line()).isEqualTo(3);
    assertThat(error.position().column()).isEqualTo(17);
    assertThat(error.kind()).isEqualTo(SyntaxErrorKind.EXPECTED_COMMA_OR_OBJECT_END);
    assertThat(error.position().excerpt()).isEqualTo("  \"name\": \"abc\" \"age\": 3");
    assertThat(error.position().caretLine()).isEqualTo("                ^");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          {"a":1 /* c */}  | 1 | 8 | COMMENT_NOT_ALLOWED
          // c             | 1 | 1 | COMMENT_NOT_ALLOWED
          {"a":1,}         | 1 | 8 | EXPECTED_PROPERTY_NAME
          [1,]             | 1 | 4 | EXPECTED_VALUE
          {'a':1}          | 1 | 2 | SINGLE_QUOTE_NOT_ALLOWED
          {"a":'x'}        | 1 | 6 | SINGLE_QUOTE_NOT_ALLOWED
          """)
  void ac06_nonStandardSyntaxIsAnError(String json, int line, int column, SyntaxErrorKind kind) {
    JsonSyntaxError error = syntaxError(json);

    assertThat(error.position().line()).isEqualTo(line);
    assertThat(error.position().column()).isEqualTo(column);
    assertThat(error.kind()).isEqualTo(kind);
  }

  @Test
  void ac09_numbersAndKeyOrderAreKept() {
    String json = "{\"price\":1.10,\"id\":12345678901234567890,\"exp\":1E+3,\"z\":1,\"a\":2}";

    assertThat(formatted(formatter.format(json, FormatStyle.COMPACT, Indent.DEFAULT)))
        .isEqualTo(json);
  }

  @Test
  void ac10_japaneseIsNotEscaped() {
    assertThat(pretty("{\"name\":\"あいう\"}", Indent.DEFAULT))
        .isEqualTo("{\n    \"name\": \"あいう\"\n}");
  }

  @Test
  void ac10_charactersThatMustBeEscapedStayEscaped() {
    String json = "[\"a\\\"b\",\"c\\\\d\",\"e\\nf\"]";

    assertThat(formatted(formatter.format(json, FormatStyle.COMPACT, Indent.DEFAULT)))
        .isEqualTo(json);
  }

  @Test
  void ac11_duplicateKeyIsAnErrorWithTheKeyName() {
    JsonSyntaxError error = syntaxError("{\"a\":1,\"a\":2}");

    assertThat(error.kind()).isEqualTo(SyntaxErrorKind.DUPLICATE_KEY);
    assertThat(error.detail()).isEqualTo("a");
    assertThat(error.position().line()).isEqualTo(1);
  }

  @Test
  void sameKeyInDifferentObjectsIsNotAnError() {
    assertThat(formatter.format("[{\"a\":1},{\"a\":2}]", FormatStyle.COMPACT, Indent.DEFAULT))
        .isInstanceOf(FormatResult.Formatted.class);
  }

  /** Jackson の英語のメッセージから、誤りの種類を正しく見分けられること（Jackson を更新したときの確認用）。 */
  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          {"a":            | UNEXPECTED_END
          {"a" 1}          | EXPECTED_COLON
          [1, 2 3]         | EXPECTED_COMMA_OR_ARRAY_END
          {"a":tru}        | UNRECOGNIZED_TOKEN
          {"a":01}         | LEADING_ZERO
          {"a":1.}         | INVALID_NUMBER
          {"a":"\\x"}      | INVALID_ESCAPE
          {"a":[1,2}       | MISMATCHED_BRACKET
          {"a":1}}         | MISMATCHED_BRACKET
          1 2              | TRAILING_CONTENT
          """)
  void otherErrorsAreClassified(String json, SyntaxErrorKind kind) {
    assertThat(syntaxError(json).kind()).isEqualTo(kind);
  }

  @Test
  void controlCharacterInStringIsAnError() {
    assertThat(syntaxError("{\"a\":\"x\ty\"}").kind())
        .isEqualTo(SyntaxErrorKind.CONTROL_CHARACTER_IN_STRING);
  }

  private String pretty(String json, Indent indent) {
    return formatted(formatter.format(json, FormatStyle.PRETTY, indent));
  }

  private static String formatted(FormatResult result) {
    assertThat(result).isInstanceOf(FormatResult.Formatted.class);
    return ((FormatResult.Formatted) result).json();
  }

  private JsonSyntaxError syntaxError(String json) {
    FormatResult result = formatter.format(json, FormatStyle.PRETTY, Indent.DEFAULT);
    assertThat(result).isInstanceOf(FormatResult.Invalid.class);
    return ((FormatResult.Invalid) result).error();
  }
}
