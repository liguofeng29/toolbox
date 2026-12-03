package com.example.toolbox.yamljson.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 入力チェック（doc/features/yaml-json/spec.md AC-12）。 */
class ConversionInputTest {

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "\n", " \t\r\n "})
  void ac12_blankInputIsRejected(String text) {
    assertThat(new ConversionInput(text).problem()).contains(InputProblem.EMPTY);
  }

  @Test
  void ac12_inputLongerThanLimitIsRejected() {
    assertThat(new ConversionInput("a".repeat(16_385)).problem()).contains(InputProblem.TOO_LONG);
  }

  @Test
  void ac12_inputAtLimitIsAccepted() {
    assertThat(new ConversionInput("a".repeat(16_384)).problem()).isEmpty();
  }
}
