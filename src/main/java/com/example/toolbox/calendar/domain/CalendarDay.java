package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.util.Optional;

/** カレンダー上の 1 日。自分の種別（平日・土曜・日曜・祝日）と「今日」かどうかを知っている。 */
public final class CalendarDay {

  private final LocalDate date;
  private final DayType type;
  private final Optional<String> holidayName;
  private final boolean today;

  private CalendarDay(LocalDate date, DayType type, Optional<String> holidayName, boolean today) {
    this.date = date;
    this.type = type;
    this.holidayName = holidayName;
    this.today = today;
  }

  static CalendarDay of(LocalDate date, Holidays holidays, LocalDate today) {
    return new CalendarDay(
        date, DayType.of(date, holidays), holidays.nameOf(date), date.equals(today));
  }

  public LocalDate date() {
    return date;
  }

  public int dayOfMonth() {
    return date.getDayOfMonth();
  }

  public DayType type() {
    return type;
  }

  public Optional<String> holidayName() {
    return holidayName;
  }

  public boolean isToday() {
    return today;
  }
}
