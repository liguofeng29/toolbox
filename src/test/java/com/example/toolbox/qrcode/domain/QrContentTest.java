package com.example.toolbox.qrcode.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 入力チェック（doc/features/qr-code/spec.md AC-07・AC-08）。 */
class QrContentTest {

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "\n", " \t\r\n "})
  void ac07_blankContentIsRejected(String text) {
    assertThat(new QrContent(text).problem()).contains(QrProblem.EMPTY);
  }

  @Test
  void ac08_contentLongerThan1000CharactersIsRejected() {
    assertThat(new QrContent("a".repeat(1_001)).problem()).contains(QrProblem.TOO_LONG);
  }

  @Test
  void ac08_contentOf1000CharactersIsAccepted() {
    assertThat(new QrContent("a".repeat(1_000)).problem()).isEmpty();
  }
}
