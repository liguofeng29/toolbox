package com.example.toolbox.calendar.domain;

import java.util.Optional;

/** 内閣府が公表した祝日データ。実装は infrastructure 層に置く。 */
public interface PublishedHolidayRepository {

  /** 指定した年の公表データを返す。公表データにない年なら空を返す。 */
  Optional<Holidays> findByYear(CalendarYear year);
}
