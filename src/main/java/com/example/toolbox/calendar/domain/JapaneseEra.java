package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 元号（doc/features/year-calendar/spec.md 4 章「和暦」）。古い順に並べる。
 *
 * <p>令和の次の元号はまだないので、令和は終わりのない元号として扱う。大正は持たないので、大正が使われていた 1926 年以前は扱わない（カレンダーは 1955 年から）。
 */
public enum JapaneseEra {
  SHOWA("昭和", LocalDate.of(1926, 12, 25)),
  HEISEI("平成", LocalDate.of(1989, 1, 8)),
  REIWA("令和", LocalDate.of(2019, 5, 1));

  private final String eraName;
  private final LocalDate firstDay;

  JapaneseEra(String eraName, LocalDate firstDay) {
    this.eraName = eraName;
    this.firstDay = firstDay;
  }

  /**
   * 西暦の年の和暦の表記。元号が変わる年は両方を「・」でつなぐ（例: 2019 → 「平成31年・令和元年」）。
   *
   * @throws IllegalArgumentException 1926 年以前（大正が使われていた年）
   */
  public static String labelOf(int year) {
    if (year <= SHOWA.firstDay.getYear()) {
      throw new IllegalArgumentException("years up to 1926 (Taisho) are not supported: " + year);
    }
    List<JapaneseEra> erasInYear =
        Arrays.stream(values()).filter(era -> era.isUsedIn(year)).toList();
    return erasInYear.stream().map(era -> era.yearLabel(year)).collect(Collectors.joining("・"));
  }

  /** その年の 1 日でも、この元号が使われていたか。 */
  private boolean isUsedIn(int year) {
    boolean startedByYearEnd = firstDay.getYear() <= year;
    boolean notEndedBeforeYearStart =
        next().map(next -> next.firstDay.isAfter(LocalDate.of(year, 1, 1))).orElse(true);
    return startedByYearEnd && notEndedBeforeYearStart;
  }

  /** 「令和8年」の形。1 年目は「元年」と書く。 */
  private String yearLabel(int year) {
    int eraYear = year - firstDay.getYear() + 1;
    return eraName + (eraYear == 1 ? "元" : String.valueOf(eraYear)) + "年";
  }

  private Optional<JapaneseEra> next() {
    int nextIndex = ordinal() + 1;
    return nextIndex < values().length ? Optional.of(values()[nextIndex]) : Optional.empty();
  }
}
