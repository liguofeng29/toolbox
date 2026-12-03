package com.example.toolbox.calendar.infrastructure;

import com.example.toolbox.calendar.domain.Holiday;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 内閣府「国民の祝日について」の CSV を読む。
 *
 * <p>形式: Shift_JIS。1 行目は見出し、2 行目以降は {@code yyyy/M/d,名称}。
 */
final class HolidayCsv {

  static final Charset CHARSET = Charset.forName("Windows-31J");
  static final String HEADER = "国民の祝日・休日月日,国民の祝日・休日名称";

  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("uuuu/M/d");

  private HolidayCsv() {}

  /**
   * CSV を読み、全ての休日を返す。
   *
   * @throws IllegalStateException 形式が不正なとき（行番号をメッセージに含める）
   */
  static List<Holiday> parse(InputStream csv) {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(csv, CHARSET))) {
      String header = reader.readLine();
      if (!HEADER.equals(header)) {
        throw new IllegalStateException("unexpected header: " + header);
      }

      List<Holiday> holidays = new ArrayList<>();
      int lineNumber = 1;
      String line;
      while ((line = reader.readLine()) != null) {
        lineNumber++;
        if (!line.isBlank()) {
          holidays.add(parseLine(line, lineNumber));
        }
      }
      return holidays;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static Holiday parseLine(String line, int lineNumber) {
    String[] columns = line.split(",", -1);
    if (columns.length != 2 || columns[1].isBlank()) {
      throw new IllegalStateException("line %d: invalid row: %s".formatted(lineNumber, line));
    }
    try {
      return new Holiday(LocalDate.parse(columns[0], DATE), columns[1]);
    } catch (DateTimeParseException e) {
      throw new IllegalStateException(
          "line %d: invalid date: %s".formatted(lineNumber, columns[0]), e);
    }
  }
}
