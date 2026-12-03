package com.example.toolbox.calendar.application;

import com.example.toolbox.calendar.domain.HolidayCalendar;
import com.example.toolbox.calendar.domain.JapaneseHolidayCalculator;
import com.example.toolbox.calendar.domain.PublishedHolidayRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** カレンダー機能のドメインサービスを Bean として登録する。 */
@Configuration
public class CalendarConfiguration {

  @Bean
  public HolidayCalendar holidayCalendar(PublishedHolidayRepository publishedHolidays) {
    return new HolidayCalendar(publishedHolidays, new JapaneseHolidayCalculator());
  }
}
