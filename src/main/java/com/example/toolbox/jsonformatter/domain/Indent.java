package com.example.toolbox.jsonformatter.domain;

import java.util.Arrays;
import java.util.Optional;

/** 整形するときのインデントの幅。 */
public enum Indent {
  TWO_SPACES("2", "  "),
  FOUR_SPACES("4", "    "),
  TAB("tab", "\t");

  public static final Indent DEFAULT = FOUR_SPACES;

  private final String formValue;
  private final String unit;

  Indent(String formValue, String unit) {
    this.formValue = formValue;
    this.unit = unit;
  }

  /** 画面から送られた値（{@code 2} / {@code 4} / {@code tab}）に対応するインデント。 */
  public static Optional<Indent> fromFormValue(String formValue) {
    return Arrays.stream(values()).filter(i -> i.formValue.equals(formValue)).findFirst();
  }

  public String formValue() {
    return formValue;
  }

  /** 指定した深さのインデント文字列。 */
  public String repeat(int depth) {
    return unit.repeat(depth);
  }
}
