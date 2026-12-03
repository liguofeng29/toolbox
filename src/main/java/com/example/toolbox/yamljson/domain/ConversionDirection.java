package com.example.toolbox.yamljson.domain;

import java.util.Arrays;
import java.util.Optional;

/** 変換の向き。 */
public enum ConversionDirection {
  YAML_TO_JSON,
  JSON_TO_YAML;

  /** 画面から送られた値（列挙子の名前）に対応する向き。 */
  public static Optional<ConversionDirection> fromFormValue(String formValue) {
    return Arrays.stream(values()).filter(d -> d.name().equals(formValue)).findFirst();
  }

  /** 入力が JSON か（JSON の誤りのときに JSON 整形へのリンクを出すため）。 */
  public boolean readsJson() {
    return this == JSON_TO_YAML;
  }
}
