package com.example.toolbox.jsonformatter.domain;

/** JSON を整形する。解析には外部のライブラリを使うので、実装は infrastructure に置く。 */
public interface JsonFormatter {

  /**
   * JSON を整形する。
   *
   * @param json 空でなく、長さが上限以内の文字列（{@link JsonInput} で確かめたもの）
   * @return 整形できたら {@link FormatResult.Formatted}、文法の誤りがあれば {@link FormatResult.Invalid}
   */
  FormatResult format(String json, FormatStyle style, Indent indent);
}
