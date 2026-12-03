package com.example.toolbox.yamljson.domain;

/** YAML と JSON を相互に変換する。外部のライブラリを使うので、実装は infrastructure に置く。 */
public interface YamlJsonConverter {

  /**
   * 変換する。値（数値の表記を含む）とキーの順番は変えない。
   *
   * @param text 空でなく、長さが上限以内の文字列（{@link ConversionInput} で確かめたもの）
   * @return 変換できたら {@link ConversionResult.Converted}、書き方の誤りがあれば {@link ConversionResult.Invalid}
   */
  ConversionResult convert(String text, ConversionDirection direction);
}
