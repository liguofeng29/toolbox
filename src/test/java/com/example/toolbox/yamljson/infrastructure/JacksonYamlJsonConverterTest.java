package com.example.toolbox.yamljson.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.toolbox.yamljson.domain.ConversionDirection;
import com.example.toolbox.yamljson.domain.ConversionError;
import com.example.toolbox.yamljson.domain.ConversionErrorKind;
import com.example.toolbox.yamljson.domain.ConversionResult;
import org.junit.jupiter.api.Test;

/** YAML ⇔ JSON の変換（doc/features/yaml-json/spec.md）。 */
class JacksonYamlJsonConverterTest {

  private final JacksonYamlJsonConverter converter = new JacksonYamlJsonConverter();

  @Test
  void ac03_yamlBecomesJsonWithIndentTwo() {
    String yaml =
        """
        name: app
        replicas: 3
        enabled: true
        owner: null
        ports:
          - 80
          - 443
        labels:
          tier: web
        empty: {}
        none: []
        """;

    assertThat(toJson(yaml))
        .isEqualTo(
            """
            {
              "name": "app",
              "replicas": 3,
              "enabled": true,
              "owner": null,
              "ports": [
                80,
                443
              ],
              "labels": {
                "tier": "web"
              },
              "empty": {},
              "none": []
            }\
            """);
  }

  @Test
  void ac04_jsonBecomesBlockStyleYamlWithoutDocumentMarker() {
    String json =
        """
        {"name":"app","ports":[80,{"name":"https","port":443}],"labels":{"tier":"web"},"note":"line1\\nline2"}
        """;

    assertThat(toYaml(json))
        .isEqualTo(
            """
            name: app
            ports:
              - 80
              - name: https
                port: 443
            labels:
              tier: web
            note: |-
              line1
              line2
            """);
  }

  @Test
  void ac04_stringsThatLookLikeOtherTypesStayQuotedInYaml() {
    String yaml = toYaml("{\"a\":\"yes\",\"b\":\"123\",\"c\":\"true\",\"d\":\"null\",\"e\":\"\"}");

    assertThat(toJson(yaml))
        .contains("\"a\": \"yes\"")
        .contains("\"b\": \"123\"")
        .contains("\"c\": \"true\"")
        .contains("\"d\": \"null\"")
        .contains("\"e\": \"\"");
  }

  @Test
  void ac05_numbersAndKeyOrderAreKeptFromYamlToJson() {
    assertThat(toJson("price: 1.10\nid: 12345678901234567890\nz: 1\na: 2\n"))
        .isEqualTo(
            """
            {
              "price": 1.10,
              "id": 12345678901234567890,
              "z": 1,
              "a": 2
            }\
            """);
  }

  @Test
  void ac05_numbersAndKeyOrderAreKeptFromJsonToYaml() {
    assertThat(toYaml("{\"price\":1.10,\"id\":12345678901234567890,\"z\":1,\"a\":2}"))
        .isEqualTo("price: 1.10\nid: 12345678901234567890\nz: 1\na: 2\n");
  }

  @Test
  void ac06_japaneseIsNotEscaped() {
    assertThat(toJson("name: 日本語\n")).contains("\"name\": \"日本語\"");
    assertThat(toYaml("{\"name\":\"日本語\"}")).isEqualTo("name: 日本語\n");
  }

  @Test
  void ac07_yesIsAStringInYaml12() {
    assertThat(toJson("flag: yes\nswitch: on\n"))
        .contains("\"flag\": \"yes\"")
        .contains("\"switch\": \"on\"");
  }

  @Test
  void ac08_aliasesAreExpanded() {
    String yaml =
        """
        base: &base
          image: nginx
        web: *base
        """;

    assertThat(toJson(yaml))
        .isEqualTo(
            """
            {
              "base": {
                "image": "nginx"
              },
              "web": {
                "image": "nginx"
              }
            }\
            """);
  }

  @Test
  void ac09_invalidYamlIsReportedWithLineAndColumn() {
    ConversionError error = error("a: 1\nb: [1, 2\nc: 3\n", ConversionDirection.YAML_TO_JSON);

    assertThat(error.kind()).isEqualTo(ConversionErrorKind.INVALID_YAML);
    assertThat(error.position().line()).isBetween(2, 4);
    assertThat(error.position().column()).isPositive();
  }

  @Test
  void ac09_invalidJsonIsReportedWithLineAndColumn() {
    ConversionError error = error("{\n  \"a\": 1\n  \"b\": 2\n}", ConversionDirection.JSON_TO_YAML);

    assertThat(error.kind()).isEqualTo(ConversionErrorKind.INVALID_JSON);
    assertThat(error.position().line()).isEqualTo(3);
    assertThat(error.position().column()).isEqualTo(3);
    assertThat(error.position().excerpt()).isEqualTo("  \"b\": 2");
  }

  @Test
  void ac09_trailingContentInJsonIsAnError() {
    assertThat(error("{} {}", ConversionDirection.JSON_TO_YAML).kind())
        .isEqualTo(ConversionErrorKind.INVALID_JSON);
  }

  @Test
  void ac10_duplicateKeyInYamlIsAnError() {
    ConversionError error = error("a: 1\na: 2\n", ConversionDirection.YAML_TO_JSON);

    assertThat(error.kind()).isEqualTo(ConversionErrorKind.DUPLICATE_KEY);
    assertThat(error.detail()).isEqualTo("a");
    assertThat(error.position().line()).isEqualTo(2);
  }

  @Test
  void ac10_duplicateKeyInJsonIsAnError() {
    ConversionError error = error("{\"a\":1,\"a\":2}", ConversionDirection.JSON_TO_YAML);

    assertThat(error.kind()).isEqualTo(ConversionErrorKind.DUPLICATE_KEY);
    assertThat(error.detail()).isEqualTo("a");
  }

  @Test
  void ac11_multipleDocumentsAreAnError() {
    ConversionError error = error("a: 1\n---\nb: 2\n", ConversionDirection.YAML_TO_JSON);

    assertThat(error.kind()).isEqualTo(ConversionErrorKind.MULTIPLE_DOCUMENTS);
  }

  @Test
  void hexAndOctalIntegersBecomeDecimalNumbers() {
    assertThat(toJson("hex: 0x1A\noctal: 0o17\n"))
        .contains("\"hex\": 26")
        .contains("\"octal\": 15");
  }

  @Test
  void coreSchemaValuesAreRecognized() {
    assertThat(toJson("a: ~\nb: True\nc: NULL\nd:\n"))
        .contains("\"a\": null")
        .contains("\"b\": true")
        .contains("\"c\": null")
        .contains("\"d\": null");
  }

  @Test
  void infinityAndNanBecomeStringsBecauseJsonHasNoSuchNumbers() {
    assertThat(toJson("a: .inf\nb: .nan\n"))
        .contains("\"a\": \".inf\"")
        .contains("\"b\": \".nan\"");
  }

  @Test
  void recursiveAliasIsAnErrorInsteadOfRunningForever() {
    ConversionResult result =
        converter.convert("a: &a\n  - *a\n", ConversionDirection.YAML_TO_JSON);

    assertThat(result).isInstanceOf(ConversionResult.Invalid.class);
  }

  @Test
  void commentOnlyYamlBecomesNull() {
    assertThat(toJson("# only a comment\n")).isEqualTo("null");
  }

  @Test
  void singleDocumentWithStartMarkerIsAccepted() {
    assertThat(toJson("---\na: 1\n")).isEqualTo("{\n  \"a\": 1\n}");
  }

  private String toJson(String yaml) {
    return converted(converter.convert(yaml, ConversionDirection.YAML_TO_JSON));
  }

  private String toYaml(String json) {
    return converted(converter.convert(json, ConversionDirection.JSON_TO_YAML));
  }

  private static String converted(ConversionResult result) {
    assertThat(result).isInstanceOf(ConversionResult.Converted.class);
    return ((ConversionResult.Converted) result).text();
  }

  private ConversionError error(String text, ConversionDirection direction) {
    ConversionResult result = converter.convert(text, direction);
    assertThat(result).isInstanceOf(ConversionResult.Invalid.class);
    return ((ConversionResult.Invalid) result).error();
  }
}
