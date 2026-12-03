package com.example.toolbox.yamljson.domain;

import java.util.Objects;
import java.util.Optional;

/** 変換する入力（YAML または JSON の文字列）。変換する前に、空でないこと・長すぎないことを確かめる。 */
public record ConversionInput(String text) {

  public static final int MAX_LENGTH = 16_384;

  public ConversionInput {
    Objects.requireNonNull(text, "text");
  }

  /** 変換できない入力なら、その不備。変換してよい入力なら空。 */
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
