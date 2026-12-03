package com.example.toolbox.jsonformatter.domain;

import com.example.toolbox.shared.ErrorPosition;
import java.util.Objects;

/**
 * JSON の文法の誤り。
 *
 * @param kind 誤りの種類
 * @param detail 説明に埋め込む値（重複したキーの名前）。なければ空文字
 * @param position 誤りの場所（行・列・抜粋）
 */
public record JsonSyntaxError(SyntaxErrorKind kind, String detail, ErrorPosition position) {

  public JsonSyntaxError {
    Objects.requireNonNull(kind, "kind");
    Objects.requireNonNull(detail, "detail");
    Objects.requireNonNull(position, "position");
  }

  /** 入力全体と行・列から作る。 */
  public static JsonSyntaxError of(
      String input, int line, int column, SyntaxErrorKind kind, String detail) {
    return new JsonSyntaxError(kind, detail, ErrorPosition.of(input, line, column));
  }
}
