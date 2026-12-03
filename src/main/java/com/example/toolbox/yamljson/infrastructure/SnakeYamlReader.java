package com.example.toolbox.yamljson.infrastructure;

import com.example.toolbox.shared.ErrorPosition;
import com.example.toolbox.yamljson.domain.ConversionError;
import com.example.toolbox.yamljson.domain.ConversionErrorKind;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Iterator;
import java.util.Locale;
import java.util.Optional;
import org.snakeyaml.engine.v2.api.LoadSettings;
import org.snakeyaml.engine.v2.api.lowlevel.Compose;
import org.snakeyaml.engine.v2.exceptions.Mark;
import org.snakeyaml.engine.v2.exceptions.MarkedYamlEngineException;
import org.snakeyaml.engine.v2.exceptions.YamlEngineException;
import org.snakeyaml.engine.v2.nodes.MappingNode;
import org.snakeyaml.engine.v2.nodes.Node;
import org.snakeyaml.engine.v2.nodes.NodeTuple;
import org.snakeyaml.engine.v2.nodes.ScalarNode;
import org.snakeyaml.engine.v2.nodes.SequenceNode;
import org.snakeyaml.engine.v2.nodes.Tag;
import org.snakeyaml.engine.v2.schema.CoreSchema;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * YAML を読み、Jackson の木構造（{@link JsonNode}）にする。
 *
 * <p>Jackson の YAML 読み込みはエイリアス（{@code *a}）を展開しないため、snakeyaml-engine で YAML のノードを組み立て、
 * 自分で木構造に変換する。スカラー値は入力の表記から作る（{@code 1.10} の表記と精度を保つため）。
 */
class SnakeYamlReader {

  /** 自分自身を参照するエイリアスで、変換が終わらなくなるのを防ぐ。 */
  private static final int MAX_DEPTH = 1_000;

  /**
   * YAML 1.2 の Core スキーマで値の型を判定する（{@code ~}・{@code True}・{@code 0x1A} なども判定する）。初期設定の JSON スキーマは
   * JSON と同じ書き方しか判定しないため。
   */
  private static final LoadSettings LOAD_SETTINGS =
      LoadSettings.builder().setSchema(new CoreSchema()).build();

  private final JsonNodeFactory nodes = JsonNodeFactory.instance;

  /** 読み込みの結果。木構造か、書き方の誤りのどちらか。 */
  sealed interface Result {
    record Read(JsonNode root) implements Result {}

    record Failed(ConversionError error) implements Result {}
  }

  Result read(String yaml) {
    try {
      Iterator<Node> documents = new Compose(LOAD_SETTINGS).composeAllFromString(yaml).iterator();
      Optional<Node> first = documents.hasNext() ? Optional.of(documents.next()) : Optional.empty();
      if (documents.hasNext()) {
        Node second = documents.next();
        return failed(yaml, second.getStartMark(), ConversionErrorKind.MULTIPLE_DOCUMENTS, "");
      }
      // コメントだけの YAML は、値がない（null）として扱う
      return new Result.Read(first.map(node -> toJson(node, 0)).orElse(nodes.nullNode()));
    } catch (DuplicateKeyException e) {
      return failed(yaml, e.mark, ConversionErrorKind.DUPLICATE_KEY, e.key);
    } catch (MarkedYamlEngineException e) {
      return failed(yaml, e.getProblemMark(), ConversionErrorKind.INVALID_YAML, "");
    } catch (YamlEngineException e) {
      return failed(yaml, Optional.empty(), ConversionErrorKind.INVALID_YAML, "");
    }
  }

  private JsonNode toJson(Node node, int depth) {
    if (depth > MAX_DEPTH) {
      throw new YamlEngineException("too deep (recursive alias?)");
    }
    return switch (node) {
      case MappingNode mapping -> toObject(mapping, depth);
      case SequenceNode sequence -> toArray(sequence, depth);
      case ScalarNode scalar -> toValue(scalar);
      default -> throw new YamlEngineException("unsupported node: " + node.getNodeType());
    };
  }

  private ObjectNode toObject(MappingNode mapping, int depth) {
    ObjectNode object = nodes.objectNode();
    for (NodeTuple entry : mapping.getValue()) {
      String key = keyOf(entry.getKeyNode());
      if (object.has(key)) {
        throw new DuplicateKeyException(key, entry.getKeyNode().getStartMark());
      }
      object.set(key, toJson(entry.getValueNode(), depth + 1));
    }
    return object;
  }

  private ArrayNode toArray(SequenceNode sequence, int depth) {
    ArrayNode array = nodes.arrayNode();
    sequence.getValue().forEach(item -> array.add(toJson(item, depth + 1)));
    return array;
  }

  /** JSON のキーは文字列なので、数値などのキーも表記のまま文字列にする。 */
  private static String keyOf(Node keyNode) {
    if (keyNode instanceof ScalarNode scalar) {
      return scalar.getValue();
    }
    throw new YamlEngineException("complex keys are not supported");
  }

  /** YAML 1.2 の型の判定（タグ）に従って値を作る。 */
  private JsonNode toValue(ScalarNode scalar) {
    String text = scalar.getValue();
    Tag tag = scalar.getTag();
    if (tag.equals(Tag.NULL)) {
      return nodes.nullNode();
    }
    if (tag.equals(Tag.BOOL)) {
      return nodes.booleanNode(Boolean.parseBoolean(text.toLowerCase(Locale.ROOT)));
    }
    if (tag.equals(Tag.INT)) {
      return nodes.numberNode(parseInteger(text));
    }
    if (tag.equals(Tag.FLOAT)) {
      return floatValue(text);
    }
    // 文字列と、独自のタグ（!Ref など）の値は、表記のまま文字列にする
    return nodes.stringNode(text);
  }

  /** YAML 1.2 の整数は 10 進数のほか、{@code 0x}（16 進数）・{@code 0o}（8 進数）で書ける。 */
  private static BigInteger parseInteger(String text) {
    String sign = text.startsWith("-") ? "-" : "";
    String digits = text.replaceFirst("^[-+]", "");
    if (digits.startsWith("0x")) {
      return new BigInteger(sign + digits.substring(2), 16);
    }
    if (digits.startsWith("0o")) {
      return new BigInteger(sign + digits.substring(2), 8);
    }
    return new BigInteger(sign + digits);
  }

  /** {@code .inf} と {@code .nan} は JSON の数値にできないので、表記のまま文字列にする。 */
  private JsonNode floatValue(String text) {
    try {
      return nodes.numberNode(new BigDecimal(text));
    } catch (NumberFormatException e) {
      return nodes.stringNode(text);
    }
  }

  private static Result failed(
      String yaml, Optional<Mark> mark, ConversionErrorKind kind, String detail) {
    // snakeyaml-engine の行・列は 0 から数えるので、1 を足す
    int line = mark.map(m -> m.getLine() + 1).orElse(1);
    int column = mark.map(m -> m.getColumn() + 1).orElse(1);
    return new Result.Failed(
        new ConversionError(kind, detail, ErrorPosition.of(yaml, line, column)));
  }

  /** 同じマッピングの中でキーが重複している（snakeyaml-engine のノードの組み立てでは検出されないため）。 */
  private static final class DuplicateKeyException extends RuntimeException {
    private final String key;
    private final transient Optional<Mark> mark;

    DuplicateKeyException(String key, Optional<Mark> mark) {
      super("duplicate key");
      this.key = key;
      this.mark = mark;
    }
  }
}
