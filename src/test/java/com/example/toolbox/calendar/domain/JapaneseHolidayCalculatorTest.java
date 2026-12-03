package com.example.toolbox.calendar.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JapaneseHolidayCalculatorTest {

  private final JapaneseHolidayCalculator calculator = new JapaneseHolidayCalculator();

  private Map<String, String> holidaysOf(int year) {
    Map<String, String> map = new LinkedHashMap<>();
    calculator
        .holidaysOf(CalendarYear.of(year))
        .asList()
        .forEach(holiday -> map.put(holiday.date().toString(), holiday.name()));
    return map;
  }

  @Test
  void resultIsMarkedAsCalculated() {
    assertThat(calculator.holidaysOf(CalendarYear.of(2028)).isCalculated()).isTrue();
  }

  /** 計算結果が内閣府 CSV の 2026 年（AC-11 の 18 日）と一致することで、ルールの正しさを確かめる。 */
  @Test
  void matchesPublishedHolidaysOf2026() {
    Map<String, String> expected = new LinkedHashMap<>();
    expected.put("2026-01-01", "元日");
    expected.put("2026-01-12", "成人の日");
    expected.put("2026-02-11", "建国記念の日");
    expected.put("2026-02-23", "天皇誕生日");
    expected.put("2026-03-20", "春分の日");
    expected.put("2026-04-29", "昭和の日");
    expected.put("2026-05-03", "憲法記念日");
    expected.put("2026-05-04", "みどりの日");
    expected.put("2026-05-05", "こどもの日");
    expected.put("2026-05-06", "休日");
    expected.put("2026-07-20", "海の日");
    expected.put("2026-08-11", "山の日");
    expected.put("2026-09-21", "敬老の日");
    expected.put("2026-09-22", "休日");
    expected.put("2026-09-23", "秋分の日");
    expected.put("2026-10-12", "スポーツの日");
    expected.put("2026-11-03", "文化の日");
    expected.put("2026-11-23", "勤労感謝の日");

    assertThat(holidaysOf(2026)).containsExactlyEntriesOf(expected);
  }

  @Test
  void ac13_holidaysOf2028() {
    assertThat(holidaysOf(2028))
        .containsEntry("2028-01-10", "成人の日")
        .containsEntry("2028-03-20", "春分の日")
        // 2028-07-17 海の日（第 3 月曜）、2028-09-22 秋分の日
        .containsEntry("2028-07-17", "海の日")
        .containsEntry("2028-09-22", "秋分の日")
        .hasSize(16);
  }

  @Test
  void substituteHolidayAfterSundayHoliday() {
    // 2029-02-11（日）建国記念の日 → 2/12 が休日
    assertThat(holidaysOf(2029)).containsEntry("2029-02-12", "休日");
  }

  @Test
  void equinoxDays() {
    assertThat(Equinox.SPRING.dateIn(CalendarYear.of(2025))).isEqualTo("2025-03-20");
    assertThat(Equinox.AUTUMN.dateIn(CalendarYear.of(2025))).isEqualTo("2025-09-23");
    assertThat(Equinox.SPRING.dateIn(CalendarYear.of(2027))).isEqualTo("2027-03-21");
  }
}
