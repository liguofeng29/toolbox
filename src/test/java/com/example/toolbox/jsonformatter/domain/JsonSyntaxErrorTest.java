package com.example.toolbox.jsonformatter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** 誤りの場所の表示（doc/features/json-formatter/spec.md AC-05）。 */
class JsonSyntaxErrorTest {

  @Test
  void ac05_excerptIsTheLineWithTheError() {
    JsonSyntaxError error = errorAt("{\n  \"a\": 1\n  \"b\": 2\n}", 3, 3);

    assertThat(error.excerpt()).isEqualTo("  \"b\": 2");
  }

  @Test
  void ac05_caretPointsAtTheColumn() {
    assertThat(errorAt("[1 2]", 1, 4).caretLine()).isEqualTo("   ^");
  }

  @Test
  void caretKeepsTabsSoThatItLinesUpWithTheExcerpt() {
    assertThat(errorAt("\t\"a\" 1", 1, 6).caretLine()).isEqualTo("\t    ^");
  }

  @Test
  void caretCanPointJustAfterTheEndOfTheLine() {
    assertThat(errorAt("{\"a\":", 1, 6).caretLine()).isEqualTo("     ^");
  }

  @Test
  void crlfLineBreaksAreSupported() {
    assertThat(errorAt("{\r\n  x\r\n}", 2, 3).excerpt()).isEqualTo("  x");
  }

  private static JsonSyntaxError errorAt(String input, int line, int column) {
    return JsonSyntaxError.of(input, line, column, SyntaxErrorKind.UNKNOWN, "");
  }
}
