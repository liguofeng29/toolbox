package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.util.List;

/** 1 年分（1〜12 月）のカレンダーと、その年の休日。 */
public final class YearCalendar {

  private final CalendarYear year;
  private final List<MonthCalendar> months;
  private final Holidays holidays;

  private YearCalendar(CalendarYear year, List<MonthCalendar> months, Holidays holidays) {
    this.year = year;
    this.months = List.copyOf(months);
    this.holidays = holidays;
  }

  public static YearCalendar of(CalendarYear year, Holidays holidays, LocalDate today) {
    List<MonthCalendar> months =
        year.months().map(yearMonth -> MonthCalendar.of(yearMonth, holidays, today)).toList();
    return new YearCalendar(year, months, holidays);
  }

  public CalendarYear year() {
    return year;
  }

  public List<MonthCalendar> months() {
    return months;
  }

  public Holidays holidays() {
    return holidays;
  }
}
