package com.example.toolbox.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** 誤りの場所の表示（JSON 整形 AC-05、YAML ⇔ JSON 変換 AC-09）。 */
class ErrorPositionTest {

  @Test
  void excerptIsTheLineWithTheError() {
    assertThat(ErrorPosition.of("{\n  \"a\": 1\n  \"b\": 2\n}", 3, 3).excerpt())
        .isEqualTo("  \"b\": 2");
  }

  @Test
  void caretPointsAtTheColumn() {
    assertThat(ErrorPosition.of("[1 2]", 1, 4).caretLine()).isEqualTo("   ^");
  }

  @Test
  void caretKeepsTabsSoThatItLinesUpWithTheExcerpt() {
    assertThat(ErrorPosition.of("\t\"a\" 1", 1, 6).caretLine()).isEqualTo("\t    ^");
  }

  @Test
  void caretCanPointJustAfterTheEndOfTheLine() {
    assertThat(ErrorPosition.of("{\"a\":", 1, 6).caretLine()).isEqualTo("     ^");
  }

  @Test
  void crlfLineBreaksAreSupported() {
    assertThat(ErrorPosition.of("{\r\n  x\r\n}", 2, 3).excerpt()).isEqualTo("  x");
  }

  @Test
  void lineOutsideTheInputHasEmptyExcerpt() {
    assertThat(ErrorPosition.of("a", 5, 1).excerpt()).isEmpty();
  }
}
