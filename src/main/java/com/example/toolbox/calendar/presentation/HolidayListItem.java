package com.example.toolbox.calendar.presentation;

import com.example.toolbox.calendar.domain.Holiday;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 祝日一覧の 1 行。日付と曜日を別の列にして幅を揃えるため、分けて持つ。
 *
 * @param monthDay 例: 「1/1」
 * @param dayOfWeek 例: 「（木）」
 * @param name 例: 「元日」
 */
public record HolidayListItem(String monthDay, String dayOfWeek, String name) {

  private static final DateTimeFormatter MONTH_DAY = DateTimeFormatter.ofPattern("M/d");
  private static final DateTimeFormatter DAY_OF_WEEK =
      DateTimeFormatter.ofPattern("（E）", Locale.JAPANESE);

  static HolidayListItem from(Holiday holiday) {
    return new HolidayListItem(
        holiday.date().format(MONTH_DAY), holiday.date().format(DAY_OF_WEEK), holiday.name());
  }
}
