package com.example.toolbox.calendar.domain;

/** ある祝日が、指定した年のいつになるかを決めるルール。 */
public interface HolidayRule {

  Holiday holidayIn(CalendarYear year);
}
