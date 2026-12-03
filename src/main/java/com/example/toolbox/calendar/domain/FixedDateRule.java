package com.example.toolbox.calendar.domain;

import java.time.MonthDay;

/** 日付が固定の祝日（例: 元日 1/1）。 */
public record FixedDateRule(String name, MonthDay monthDay) implements HolidayRule {

  @Override
  public Holiday holidayIn(CalendarYear year) {
    return new Holiday(year.dateOf(monthDay), name);
  }
}
