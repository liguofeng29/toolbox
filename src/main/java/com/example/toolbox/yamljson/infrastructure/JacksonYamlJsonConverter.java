package com.example.toolbox.yamljson.infrastructure;

import com.example.toolbox.shared.ErrorPosition;
import com.example.toolbox.yamljson.domain.ConversionDirection;
import com.example.toolbox.yamljson.domain.ConversionError;
import com.example.toolbox.yamljson.domain.ConversionErrorKind;
import com.example.toolbox.yamljson.domain.ConversionResult;
import com.example.toolbox.yamljson.domain.YamlJsonConverter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.yaml.YAMLMapper;
import tools.jackson.dataformat.yaml.YAMLWriteFeature;

/**
 * YAML と JSON を相互に変換する。いったん木構造（{@link JsonNode}）に読み込み、もう一方の形式で書き出す。
 *
 * <ul>
 *   <li>YAML の読み込み: {@link SnakeYamlReader}（エイリアスを展開するため）
 *   <li>JSON の読み書き・YAML の書き出し: Jackson
 * </ul>
 *
 * <p>小数は {@code BigDecimal} で扱う（{@code 1.10} の表記と精度を保つため）。キーの重複は誤りにする。
 */
public class JacksonYamlJsonConverter implements YamlJsonConverter {

  private static final Pattern DUPLICATE_PROPERTY =
      Pattern.compile("Duplicate Object property \"(.*)\"");

  private final SnakeYamlReader yamlReader = new SnakeYamlReader();

  /** YAML の出力: ブロック形式、先頭の --- なし、引用符は必要なときだけ（数字に見える文字列には付ける）。 */
  private final YAMLMapper yamlMapper =
      YAMLMapper.builder()
          .disable(YAMLWriteFeature.WRITE_DOC_START_MARKER)
          .enable(YAMLWriteFeature.MINIMIZE_QUOTES)
          .enable(YAMLWriteFeature.ALWAYS_QUOTE_NUMBERS_AS_STRINGS)
          .enable(YAMLWriteFeature.LITERAL_BLOCK_STYLE)
          .enable(YAMLWriteFeature.INDENT_ARRAYS_WITH_INDICATOR)
          .build();

  private final JsonMapper jsonMapper =
      JsonMapper.builder()
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          .build();

  /** JSON の出力: インデント 2、改行は LF、{@code "key": value}、空のオブジェクト・配列は {@code {}}・{@code []}。 */
  private final DefaultPrettyPrinter jsonPrettyPrinter = createJsonPrettyPrinter();

  @Override
  public ConversionResult convert(String text, ConversionDirection direction) {
    return switch (direction) {
      case YAML_TO_JSON -> yamlToJson(text);
      case JSON_TO_YAML -> jsonToYaml(text);
    };
  }

  private ConversionResult yamlToJson(String yaml) {
    return switch (yamlReader.read(yaml)) {
      case SnakeYamlReader.Result.Read read ->
          new ConversionResult.Converted(
              jsonMapper.writer().with(jsonPrettyPrinter).writeValueAsString(read.root()));
      case SnakeYamlReader.Result.Failed failed -> new ConversionResult.Invalid(failed.error());
    };
  }

  private ConversionResult jsonToYaml(String json) {
    try {
      JsonNode root = jsonMapper.readTree(json);
      return new ConversionResult.Converted(yamlMapper.writeValueAsString(root));
    } catch (JacksonException e) {
      return invalidJson(json, e);
    }
  }

  /** キーの重複なら {@link ConversionErrorKind#DUPLICATE_KEY}、それ以外は JSON の書き方の誤りにする。 */
  private static ConversionResult invalidJson(String json, JacksonException e) {
    Matcher duplicate = DUPLICATE_PROPERTY.matcher(e.getOriginalMessage());
    if (duplicate.find()) {
      return invalid(json, e.getLocation(), ConversionErrorKind.DUPLICATE_KEY, duplicate.group(1));
    }
    return invalid(json, e.getLocation(), ConversionErrorKind.INVALID_JSON, "");
  }

  /** 場所が分からない誤り（まれ）は、1 行目 1 文字目として扱う。 */
  private static ConversionResult invalid(
      String input, TokenStreamLocation location, ConversionErrorKind kind, String detail) {
    int line = location == null ? 1 : Math.max(location.getLineNr(), 1);
    int column = location == null ? 1 : Math.max(location.getColumnNr(), 1);
    return new ConversionResult.Invalid(
        new ConversionError(kind, detail, ErrorPosition.of(input, line, column)));
  }

  private static DefaultPrettyPrinter createJsonPrettyPrinter() {
    Separators separators =
        Separators.createDefaultInstance()
            .withObjectNameValueSpacing(Separators.Spacing.AFTER)
            .withObjectEmptySeparator("")
            .withArrayEmptySeparator("");
    DefaultIndenter indenter = new DefaultIndenter("  ", "\n");
    return new DefaultPrettyPrinter(separators)
        .withObjectIndenter(indenter)
        .withArrayIndenter(indenter);
  }
}
