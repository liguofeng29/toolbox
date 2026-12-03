package com.example.toolbox.calendar.domain;

/** 年ごとの休日を決める。公表データがあればそれを使い、なければ計算する。 */
public final class HolidayCalendar {

  private final PublishedHolidayRepository publishedHolidays;
  private final JapaneseHolidayCalculator calculator;

  public HolidayCalendar(
      PublishedHolidayRepository publishedHolidays, JapaneseHolidayCalculator calculator) {
    this.publishedHolidays = publishedHolidays;
    this.calculator = calculator;
  }

  public Holidays holidaysOf(CalendarYear year) {
    return publishedHolidays.findByYear(year).orElseGet(() -> calculator.holidaysOf(year));
  }
}
