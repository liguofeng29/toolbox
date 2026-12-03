package com.example.toolbox.calendar.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** カレンダー上の日の種別。祝日は曜日より優先する。 */
public enum DayType {
  WEEKDAY,
  SATURDAY,
  SUNDAY,
  HOLIDAY;

  static DayType of(LocalDate date, Holidays holidays) {
    if (holidays.contains(date)) {
      return HOLIDAY;
    }
    DayOfWeek dayOfWeek = date.getDayOfWeek();
    if (dayOfWeek == DayOfWeek.SUNDAY) {
      return SUNDAY;
    }
    return dayOfWeek == DayOfWeek.SATURDAY ? SATURDAY : WEEKDAY;
  }
}
