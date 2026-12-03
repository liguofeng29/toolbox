package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 1 か月分のカレンダー（日曜始まり）。 */
public final class MonthCalendar {

  private final YearMonth yearMonth;
  private final List<Week> weeks;

  private MonthCalendar(YearMonth yearMonth, List<Week> weeks) {
    this.yearMonth = yearMonth;
    this.weeks = List.copyOf(weeks);
  }

  static MonthCalendar of(YearMonth yearMonth, Holidays holidays, LocalDate today) {
    List<Optional<CalendarDay>> cells = new ArrayList<>();
    int leadingBlanks = yearMonth.atDay(1).getDayOfWeek().getValue() % Week.DAYS;
    for (int i = 0; i < leadingBlanks; i++) {
      cells.add(Optional.empty());
    }
    for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
      cells.add(Optional.of(CalendarDay.of(yearMonth.atDay(day), holidays, today)));
    }
    while (cells.size() % Week.DAYS != 0) {
      cells.add(Optional.empty());
    }

    List<Week> weeks = new ArrayList<>();
    for (int i = 0; i < cells.size(); i += Week.DAYS) {
      weeks.add(new Week(cells.subList(i, i + Week.DAYS)));
    }
    return new MonthCalendar(yearMonth, weeks);
  }

  public int month() {
    return yearMonth.getMonthValue();
  }

  public List<Week> weeks() {
    return weeks;
  }
}
