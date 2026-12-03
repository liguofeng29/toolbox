package com.example.toolbox.calendar.application;

import com.example.toolbox.calendar.domain.CalendarYear;
import com.example.toolbox.calendar.domain.HolidayCalendar;
import com.example.toolbox.calendar.domain.YearCalendar;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/** 年間カレンダーを表示するユースケース。 */
@Service
public class YearCalendarService {

  private final HolidayCalendar holidayCalendar;
  private final Clock clock;

  public YearCalendarService(HolidayCalendar holidayCalendar, Clock clock) {
    this.holidayCalendar = holidayCalendar;
    this.clock = clock;
  }

  public YearCalendar calendarOf(CalendarYear year) {
    return YearCalendar.of(year, holidayCalendar.holidaysOf(year), today());
  }

  public CalendarYear currentYear() {
    return CalendarYear.from(today());
  }

  public LocalDate today() {
    return LocalDate.now(clock);
  }
}
