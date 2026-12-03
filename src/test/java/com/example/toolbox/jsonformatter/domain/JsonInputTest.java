package com.example.toolbox.jsonformatter.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 入力チェック（doc/features/json-formatter/spec.md AC-07・AC-08）。 */
class JsonInputTest {

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "\n", " \t\r\n "})
  void ac07_blankInputIsRejected(String text) {
    assertThat(new JsonInput(text).problem()).contains(InputProblem.EMPTY);
  }

  @Test
  void ac08_inputLongerThanLimitIsRejected() {
    String tooLong = "1".repeat(JsonInput.MAX_LENGTH + 1);

    assertThat(new JsonInput(tooLong).problem()).contains(InputProblem.TOO_LONG);
  }

  @Test
  void ac08_inputAtLimitIsAccepted() {
    String atLimit = "1".repeat(16_384);

    assertThat(new JsonInput(atLimit).problem()).isEmpty();
  }
}
