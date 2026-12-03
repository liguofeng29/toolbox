package com.example.toolbox.calendar.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HolidayCalendarTest {

  private static final CalendarYear PUBLISHED_YEAR = CalendarYear.of(2027);

  /** 2027 年だけ公表データを持つリポジトリ。 */
  private final PublishedHolidayRepository repository =
      year ->
          year.equals(PUBLISHED_YEAR)
              ? Optional.of(
                  Holidays.published(List.of(new Holiday(LocalDate.of(2027, 1, 1), "元日"))))
              : Optional.empty();

  private final HolidayCalendar holidayCalendar =
      new HolidayCalendar(repository, new JapaneseHolidayCalculator());

  @Test
  void usesPublishedHolidaysWhenAvailable() {
    Holidays holidays = holidayCalendar.holidaysOf(PUBLISHED_YEAR);
    assertThat(holidays.isCalculated()).isFalse();
    assertThat(holidays.count()).isEqualTo(1);
  }

  @Test
  void calculatesHolidaysWhenNotPublished() {
    Holidays holidays = holidayCalendar.holidaysOf(CalendarYear.of(2028));
    assertThat(holidays.isCalculated()).isTrue();
    assertThat(holidays.nameOf(LocalDate.of(2028, 1, 10))).contains("成人の日");
  }
}
