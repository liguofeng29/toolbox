package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.time.YearMonth;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * カレンダーで扱える年（{@value #MIN}〜{@value #MAX}）。
 *
 * <p>下限は内閣府の祝日 CSV の最初の年、上限は春分・秋分の近似式が有効な最後の年。
 */
public record CalendarYear(int value) {

  public static final int MIN = 1955;
  public static final int MAX = 2099;

  public CalendarYear {
    if (!isSupported(value)) {
      throw new IllegalArgumentException(
          "year must be between %d and %d: %d".formatted(MIN, MAX, value));
    }
  }

  public static CalendarYear of(int value) {
    return new CalendarYear(value);
  }

  public static CalendarYear from(LocalDate date) {
    return new CalendarYear(date.getYear());
  }

  /** 文字列を年として解釈する。整数でない・範囲外の場合は空を返す。 */
  public static Optional<CalendarYear> parse(String text) {
    if (text == null) {
      return Optional.empty();
    }
    try {
      int value = Integer.parseInt(text.strip());
      return isSupported(value) ? Optional.of(new CalendarYear(value)) : Optional.empty();
    } catch (NumberFormatException e) {
      return Optional.empty();
    }
  }

  private static boolean isSupported(int value) {
    return MIN <= value && value <= MAX;
  }

  /** 和暦の表記（例: 「令和8年」、元号が変わる年は「平成31年・令和元年」）。 */
  public String japaneseEraLabel() {
    return JapaneseEra.labelOf(value);
  }

  public boolean hasPrevious() {
    return value > MIN;
  }

  public boolean hasNext() {
    return value < MAX;
  }

  public CalendarYear previous() {
    return new CalendarYear(value - 1);
  }

  public CalendarYear next() {
    return new CalendarYear(value + 1);
  }

  public LocalDate dateOf(MonthDay monthDay) {
    return monthDay.atYear(value);
  }

  public YearMonth monthOf(Month month) {
    return YearMonth.of(value, month);
  }

  public Stream<YearMonth> months() {
    return IntStream.rangeClosed(1, 12).mapToObj(month -> YearMonth.of(value, month));
  }
}
