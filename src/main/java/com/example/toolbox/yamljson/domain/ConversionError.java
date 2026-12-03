package com.example.toolbox.yamljson.domain;

import com.example.toolbox.shared.ErrorPosition;
import java.util.Objects;

/**
 * 入力の書き方の誤り。
 *
 * @param kind 誤りの種類
 * @param detail 説明に埋め込む値（重複したキーの名前）。なければ空文字
 * @param position 誤りの場所（行・列・抜粋）
 */
public record ConversionError(ConversionErrorKind kind, String detail, ErrorPosition position) {

  public ConversionError {
    Objects.requireNonNull(kind, "kind");
    Objects.requireNonNull(detail, "detail");
    Objects.requireNonNull(position, "position");
  }
}
