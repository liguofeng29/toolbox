package com.example.toolbox.regextester.domain;

import java.util.Objects;
import java.util.Optional;

/**
 * 一致の中のグループ（{@code (...)}・{@code (?<name>...)}）。
 *
 * @param number グループの番号（1 から）
 * @param name 名前付きグループの名前。名前がなければ空
 * @param value グループが一致した文字列。グループが一致しなかったときは空
 */
public record RegexGroup(int number, Optional<String> name, Optional<String> value) {

  public RegexGroup {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(value, "value");
  }

  /** 画面に出す見出し。例: {@code 1}、{@code 1 (year)} */
  public String label() {
    return name.map(n -> number + " (" + n + ")").orElse(String.valueOf(number));
  }
}
