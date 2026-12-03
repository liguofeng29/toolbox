package com.example.toolbox.calendar.domain;

/** 休日データの出どころ。 */
public enum HolidaySource {
  /** 内閣府が公表したデータ（同梱 CSV）。 */
  PUBLISHED,
  /** 公表データがないため、法律ルールで計算した値。 */
  CALCULATED
}
