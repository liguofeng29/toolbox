package com.example.toolbox.calendar.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;

/** 第 n 月曜日の祝日（ハッピーマンデー制度。例: 成人の日 = 1 月第 2 月曜）。 */
public record HappyMondayRule(String name, Month month, int ordinal) implements HolidayRule {

  public HappyMondayRule {
    if (ordinal < 1 || ordinal > 4) {
      throw new IllegalArgumentException("ordinal must be 1-4: " + ordinal);
    }
  }

  @Override
  public Holiday holidayIn(CalendarYear year) {
    LocalDate firstDay = year.monthOf(month).atDay(1);
    LocalDate nthMonday =
        firstDay.with(TemporalAdjusters.dayOfWeekInMonth(ordinal, DayOfWeek.MONDAY));
    return new Holiday(nthMonday, name);
  }
}
