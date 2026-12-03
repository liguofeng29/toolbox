package com.example.toolbox.calendar.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class YearCalendarTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

  private final JapaneseHolidayCalculator holidayCalculator = new JapaneseHolidayCalculator();

  private YearCalendar calendarOf(int year) {
    CalendarYear calendarYear = CalendarYear.of(year);
    return YearCalendar.of(calendarYear, holidayCalculator.holidaysOf(calendarYear), TODAY);
  }

  private static List<CalendarDay> days(YearCalendar calendar) {
    return calendar.months().stream()
        .flatMap(month -> month.weeks().stream())
        .flatMap(week -> week.cells().stream())
        .flatMap(Optional::stream)
        .toList();
  }

  private static CalendarDay dayOf(YearCalendar calendar, LocalDate date) {
    return days(calendar).stream().filter(d -> d.date().equals(date)).findFirst().orElseThrow();
  }

  @Test
  void ac02_hasTwelveMonthsAndEveryDayOfYear() {
    YearCalendar calendar = calendarOf(2026);
    assertThat(calendar.months())
        .extracting(MonthCalendar::month)
        .containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);
    assertThat(days(calendar)).hasSize(365);
  }

  @Test
  void monthStartsOnSundayColumn() {
    MonthCalendar january = calendarOf(2026).months().getFirst();
    // 2026-01-01 は木曜日 → 日〜水の 4 マスが空
    List<Optional<CalendarDay>> firstWeek = january.weeks().getFirst().cells();
    assertThat(firstWeek.subList(0, 4)).allMatch(Optional::isEmpty);
    assertThat(firstWeek.get(4)).hasValueSatisfying(d -> assertThat(d.dayOfMonth()).isEqualTo(1));
    assertThat(january.weeks()).hasSize(5);
  }

  @Test
  void ac07_dayTypes() {
    YearCalendar calendar = calendarOf(2026);
    assertThat(dayOf(calendar, LocalDate.of(2026, 1, 1)).type()).isEqualTo(DayType.HOLIDAY);
    assertThat(dayOf(calendar, LocalDate.of(2026, 1, 1)).holidayName()).contains("元日");
    assertThat(dayOf(calendar, LocalDate.of(2026, 1, 2)).type()).isEqualTo(DayType.WEEKDAY);
    assertThat(dayOf(calendar, LocalDate.of(2026, 1, 3)).type()).isEqualTo(DayType.SATURDAY);
    assertThat(dayOf(calendar, LocalDate.of(2026, 1, 4)).type()).isEqualTo(DayType.SUNDAY);
    assertThat(dayOf(calendar, LocalDate.of(2026, 1, 4)).holidayName()).isEmpty();
    // 日曜日の祝日は HOLIDAY（2026-05-03 憲法記念日）
    assertThat(dayOf(calendar, LocalDate.of(2026, 5, 3)).type()).isEqualTo(DayType.HOLIDAY);
  }

  @Test
  void ac08_onlyTodayIsMarked() {
    assertThat(days(calendarOf(2026)))
        .filteredOn(CalendarDay::isToday)
        .extracting(CalendarDay::date)
        .containsExactly(TODAY);
    assertThat(days(calendarOf(2025))).noneMatch(CalendarDay::isToday);
  }
}
