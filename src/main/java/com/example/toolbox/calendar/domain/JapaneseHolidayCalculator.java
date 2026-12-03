package com.example.toolbox.calendar.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

/**
 * 現行の「国民の祝日に関する法律」に基づいて休日を計算する（設計書 5.2）。
 *
 * <p>公表データ（CSV）がない年に使う。過去の特例や改正前の祝日は扱わない。
 */
public final class JapaneseHolidayCalculator {

  /** 国民の休日・振替休日の名称。内閣府 CSV の表記に合わせる。 */
  static final String DERIVED_HOLIDAY_NAME = "休日";

  public Holidays holidaysOf(CalendarYear year) {
    Map<LocalDate, Holiday> nationalHolidays = nationalHolidaysOf(year);
    Map<LocalDate, Holiday> holidays = new TreeMap<>(nationalHolidays);
    addCitizensHolidays(nationalHolidays, holidays);
    addSubstituteHolidays(nationalHolidays, holidays);
    return Holidays.calculated(holidays.values());
  }

  private static Map<LocalDate, Holiday> nationalHolidaysOf(CalendarYear year) {
    Map<LocalDate, Holiday> holidays = new TreeMap<>();
    for (HolidayRule rule : JapaneseHolidayRules.CURRENT_LAW) {
      Holiday holiday = rule.holidayIn(year);
      holidays.put(holiday.date(), holiday);
    }
    return holidays;
  }

  /** 国民の休日: 前日と翌日が祝日である、祝日でない日（日曜日を除く）。 */
  private static void addCitizensHolidays(
      Map<LocalDate, Holiday> nationalHolidays, Map<LocalDate, Holiday> holidays) {
    for (LocalDate holiday : nationalHolidays.keySet()) {
      LocalDate nextDay = holiday.plusDays(1);
      boolean sandwiched =
          !nationalHolidays.containsKey(nextDay)
              && nationalHolidays.containsKey(nextDay.plusDays(1));
      if (sandwiched && nextDay.getDayOfWeek() != DayOfWeek.SUNDAY) {
        holidays.put(nextDay, new Holiday(nextDay, DERIVED_HOLIDAY_NAME));
      }
    }
  }

  /** 振替休日: 祝日が日曜日のとき、その後の最初の休日でない日。 */
  private static void addSubstituteHolidays(
      Map<LocalDate, Holiday> nationalHolidays, Map<LocalDate, Holiday> holidays) {
    for (LocalDate holiday : nationalHolidays.keySet()) {
      if (holiday.getDayOfWeek() != DayOfWeek.SUNDAY) {
        continue;
      }
      LocalDate substitute = holiday.plusDays(1);
      while (holidays.containsKey(substitute)) {
        substitute = substitute.plusDays(1);
      }
      holidays.put(substitute, new Holiday(substitute, DERIVED_HOLIDAY_NAME));
    }
  }
}
