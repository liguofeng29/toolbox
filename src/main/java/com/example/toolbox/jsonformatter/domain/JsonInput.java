package com.example.toolbox.jsonformatter.domain;

import java.util.Objects;
import java.util.Optional;

/** 利用者が入力した JSON の文字列。整形する前に、空でないこと・長すぎないことを確かめる。 */
public record JsonInput(String text) {

  public static final int MAX_LENGTH = 16_384;

  public JsonInput {
    Objects.requireNonNull(text, "text");
  }

  /** 整形できない入力なら、その不備。整形してよい入力なら空。 */
  public Optional<InputProblem> problem() {
    if (text.isBlank()) {
      return Optional.of(InputProblem.EMPTY);
    }
    if (text.length() > MAX_LENGTH) {
      return Optional.of(InputProblem.TOO_LONG);
    }
    return Optional.empty();
  }
}
