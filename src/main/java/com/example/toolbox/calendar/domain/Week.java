package com.example.toolbox.calendar.domain;

import java.util.List;
import java.util.Optional;

/** 日曜始まりの 1 週間。月の範囲外のマスは空。 */
public record Week(List<Optional<CalendarDay>> cells) {

  static final int DAYS = 7;

  public Week {
    if (cells.size() != DAYS) {
      throw new IllegalArgumentException("a week must have 7 cells: " + cells.size());
    }
    cells = List.copyOf(cells);
  }
}
