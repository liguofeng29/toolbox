package com.example.toolbox.calendar.domain;

/** 春分の日・秋分の日。 */
public record EquinoxRule(String name, Equinox equinox) implements HolidayRule {

  @Override
  public Holiday holidayIn(CalendarYear year) {
    return new Holiday(equinox.dateIn(year), name);
  }
}
