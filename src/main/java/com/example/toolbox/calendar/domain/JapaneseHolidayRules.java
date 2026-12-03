package com.example.toolbox.calendar.domain;

import java.time.Month;
import java.time.MonthDay;
import java.util.List;

/** 現行の「国民の祝日に関する法律」の祝日（設計書 5.2 の表と同じ順）。 */
final class JapaneseHolidayRules {

  static final List<HolidayRule> CURRENT_LAW =
      List.of(
          fixed("元日", 1, 1),
          new HappyMondayRule("成人の日", Month.JANUARY, 2),
          fixed("建国記念の日", 2, 11),
          fixed("天皇誕生日", 2, 23),
          new EquinoxRule("春分の日", Equinox.SPRING),
          fixed("昭和の日", 4, 29),
          fixed("憲法記念日", 5, 3),
          fixed("みどりの日", 5, 4),
          fixed("こどもの日", 5, 5),
          new HappyMondayRule("海の日", Month.JULY, 3),
          fixed("山の日", 8, 11),
          new HappyMondayRule("敬老の日", Month.SEPTEMBER, 3),
          new EquinoxRule("秋分の日", Equinox.AUTUMN),
          new HappyMondayRule("スポーツの日", Month.OCTOBER, 2),
          fixed("文化の日", 11, 3),
          fixed("勤労感謝の日", 11, 23));

  private JapaneseHolidayRules() {}

  private static HolidayRule fixed(String name, int month, int day) {
    return new FixedDateRule(name, MonthDay.of(month, day));
  }
}
