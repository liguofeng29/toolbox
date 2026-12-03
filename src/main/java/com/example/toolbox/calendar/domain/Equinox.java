package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.time.Month;

/** 春分・秋分。日付は 1980〜2099 年で有効な近似式で求める。 */
public enum Equinox {
  SPRING(Month.MARCH, 20.8431),
  AUTUMN(Month.SEPTEMBER, 23.2488);

  private static final int BASE_YEAR = 1980;
  private static final double DAYS_SHIFT_PER_YEAR = 0.242194;

  private final Month month;
  private final double baseDay;

  Equinox(Month month, double baseDay) {
    this.month = month;
    this.baseDay = baseDay;
  }

  public LocalDate dateIn(CalendarYear year) {
    int elapsed = year.value() - BASE_YEAR;
    int day = (int) Math.floor(baseDay + DAYS_SHIFT_PER_YEAR * elapsed - Math.floor(elapsed / 4.0));
    return LocalDate.of(year.value(), month, day);
  }
}
