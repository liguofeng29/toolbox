package com.example.toolbox.portal.infrastructure;

import com.example.toolbox.portal.domain.ComponentKind;
import com.example.toolbox.portal.domain.ThirdPartyComponent;
import com.example.toolbox.portal.domain.ThirdPartyComponentRepository;
import com.example.toolbox.portal.domain.ThirdPartyComponents;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * アプリに同梱した一覧（{@code src/main/resources/third-party-licenses.csv}）を読む。
 *
 * <p>形式: UTF-8。1 行目は見出し、2 行目以降は {@code 種類,名前,URL,ライセンス,成果物}。成果物（jar）は {@code グループ:成果物}
 * を半角スペースで区切って並べる。値にカンマは使えない。
 */
public class BundledThirdPartyComponentRepository implements ThirdPartyComponentRepository {

  static final String RESOURCE = "third-party-licenses.csv";
  static final String HEADER = "種類,名前,URL,ライセンス,成果物";

  private static final int COLUMNS = 5;

  @Override
  public ThirdPartyComponents findAll() {
    try (InputStream csv = getClass().getClassLoader().getResourceAsStream(RESOURCE)) {
      if (csv == null) {
        throw new IllegalStateException("bundled resource not found: " + RESOURCE);
      }
      return new ThirdPartyComponents(parse(csv));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * @throws IllegalStateException 形式が不正なとき（行番号をメッセージに含める）
   */
  static List<ThirdPartyComponent> parse(InputStream csv) throws IOException {
    BufferedReader reader = new BufferedReader(new InputStreamReader(csv, StandardCharsets.UTF_8));
    String header = reader.readLine();
    if (!HEADER.equals(header)) {
      throw new IllegalStateException("unexpected header: " + header);
    }

    List<ThirdPartyComponent> components = new ArrayList<>();
    int lineNumber = 1;
    String line;
    while ((line = reader.readLine()) != null) {
      lineNumber++;
      if (!line.isBlank()) {
        components.add(parseLine(line, lineNumber));
      }
    }
    return components;
  }

  private static ThirdPartyComponent parseLine(String line, int lineNumber) {
    String[] columns = line.split(",", -1);
    if (columns.length != COLUMNS) {
      throw new IllegalStateException(
          "line %d: expected %d columns: %s".formatted(lineNumber, COLUMNS, line));
    }
    try {
      return new ThirdPartyComponent(
          ComponentKind.valueOf(columns[0]),
          columns[1],
          columns[2],
          columns[3],
          artifactsOf(columns[4]));
    } catch (IllegalArgumentException e) {
      throw new IllegalStateException("line %d: %s".formatted(lineNumber, e.getMessage()), e);
    }
  }

  private static Set<String> artifactsOf(String column) {
    return Arrays.stream(column.trim().split(" +"))
        .filter(artifact -> !artifact.isEmpty())
        .collect(Collectors.toSet());
  }
}
