package com.example.toolbox.jsonformatter.infrastructure;

import com.example.toolbox.jsonformatter.domain.FormatResult;
import com.example.toolbox.jsonformatter.domain.FormatStyle;
import com.example.toolbox.jsonformatter.domain.Indent;
import com.example.toolbox.jsonformatter.domain.JsonFormatter;
import com.example.toolbox.jsonformatter.domain.JsonSyntaxError;
import com.example.toolbox.jsonformatter.domain.JsonTextBuilder;
import com.example.toolbox.jsonformatter.domain.SyntaxErrorKind;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.core.json.JsonFactory;

/**
 * Jackson のストリーミング API で JSON を解析し、要素を 1 つずつ {@link JsonTextBuilder} に書き写す。
 *
 * <p>Jackson の初期設定は JSON の標準どおり（コメント・末尾のカンマ・シングルクォートは誤り）。キーの重複も誤りにする。
 */
public class JacksonJsonFormatter implements JsonFormatter {

  private final JsonFactory factory =
      JsonFactory.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();

  @Override
  public FormatResult format(String json, FormatStyle style, Indent indent) {
    try (JsonParser parser = factory.createParser(ObjectReadContext.empty(), json)) {
      JsonTextBuilder builder = new JsonTextBuilder(style, indent);
      copyRootValue(parser, builder);
      if (parser.nextToken() != null) {
        return invalid(json, parser.currentTokenLocation(), SyntaxErrorKind.TRAILING_CONTENT, "");
      }
      return new FormatResult.Formatted(builder.build());
    } catch (StreamReadException e) {
      String message = e.getOriginalMessage();
      return invalid(
          json,
          e.getLocation(),
          JacksonErrorKinds.kindOf(message),
          JacksonErrorKinds.duplicateKeyOf(message).orElse(""));
    }
  }

  /** 最初の値（オブジェクトなら閉じ括弧まで）を書き写す。 */
  private void copyRootValue(JsonParser parser, JsonTextBuilder builder) {
    int depth = 0;
    do {
      JsonToken token = parser.nextToken();
      copyToken(token, parser, builder);
      if (token.isStructStart()) {
        depth++;
      } else if (token.isStructEnd()) {
        depth--;
      }
    } while (depth > 0);
  }

  private void copyToken(JsonToken token, JsonParser parser, JsonTextBuilder builder) {
    switch (token) {
      case START_OBJECT -> builder.startObject();
      case END_OBJECT -> builder.endObject();
      case START_ARRAY -> builder.startArray();
      case END_ARRAY -> builder.endArray();
      case PROPERTY_NAME -> builder.propertyName(parser.getString());
      case VALUE_STRING -> builder.stringValue(parser.getString());
      // 数値は getString() で入力の表記のまま取り出す（1.10 や大きな整数の精度を保つため）
      default -> builder.literalValue(parser.getString());
    }
  }

  private static FormatResult invalid(
      String json, TokenStreamLocation location, SyntaxErrorKind kind, String detail) {
    return new FormatResult.Invalid(
        JsonSyntaxError.of(json, location.getLineNr(), location.getColumnNr(), kind, detail));
  }
}
