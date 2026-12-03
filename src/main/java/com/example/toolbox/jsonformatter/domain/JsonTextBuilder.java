package com.example.toolbox.jsonformatter.domain;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 解析した JSON の要素（括弧・キー・値）を順に受け取り、整形した文字列を組み立てる。
 *
 * <p>数値・{@code true}・{@code false}・{@code null} は入力の表記のまま書き写す（値を変えないため）。
 */
public final class JsonTextBuilder {

  private final StringBuilder out = new StringBuilder();
  private final FormatStyle style;
  private final Indent indent;

  /** 開いているオブジェクト・配列ごとに、もう要素を書いたかどうか。先頭が一番内側。 */
  private final Deque<Boolean> openContainers = new ArrayDeque<>();

  /** 直前にキーを書いたか（次の値の前にカンマや改行を入れない）。 */
  private boolean afterPropertyName;

  public JsonTextBuilder(FormatStyle style, Indent indent) {
    this.style = style;
    this.indent = indent;
  }

  public void startObject() {
    startContainer('{');
  }

  public void endObject() {
    endContainer('}');
  }

  public void startArray() {
    startContainer('[');
  }

  public void endArray() {
    endContainer(']');
  }

  public void propertyName(String name) {
    beforeEntry();
    appendQuoted(name);
    out.append(style == FormatStyle.PRETTY ? ": " : ":");
    afterPropertyName = true;
  }

  public void stringValue(String value) {
    beforeValue();
    appendQuoted(value);
  }

  /** 数値・{@code true}・{@code false}・{@code null} を、入力の表記のまま書く。 */
  public void literalValue(String text) {
    beforeValue();
    out.append(text);
  }

  public String build() {
    return out.toString();
  }

  private void startContainer(char open) {
    beforeValue();
    out.append(open);
    openContainers.push(false);
  }

  private void endContainer(char close) {
    boolean hasEntries = openContainers.pop();
    if (hasEntries) {
      newLine();
    }
    out.append(close);
  }

  private void beforeValue() {
    if (afterPropertyName) {
      afterPropertyName = false;
      return;
    }
    if (!openContainers.isEmpty()) {
      beforeEntry();
    }
  }

  /** オブジェクト・配列の中の要素の前に、カンマと改行・インデントを入れる。 */
  private void beforeEntry() {
    boolean hasEntries = openContainers.pop();
    if (hasEntries) {
      out.append(',');
    }
    openContainers.push(true);
    newLine();
  }

  private void newLine() {
    if (style == FormatStyle.PRETTY) {
      out.append('\n').append(indent.repeat(openContainers.size()));
    }
  }

  /** JSON で必ずエスケープが必要な文字だけをエスケープする（日本語などはそのまま）。 */
  private void appendQuoted(String value) {
    out.append('"');
    for (char c : value.toCharArray()) {
      switch (c) {
        case '"' -> out.append("\\\"");
        case '\\' -> out.append("\\\\");
        case '\n' -> out.append("\\n");
        case '\r' -> out.append("\\r");
        case '\t' -> out.append("\\t");
        case '\b' -> out.append("\\b");
        case '\f' -> out.append("\\f");
        default -> {
          if (c < 0x20) {
            out.append("\\u%04x".formatted((int) c));
          } else {
            out.append(c);
          }
        }
      }
    }
    out.append('"');
  }
}
