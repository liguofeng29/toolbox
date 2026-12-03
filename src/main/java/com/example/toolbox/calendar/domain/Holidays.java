package com.example.toolbox.calendar.domain;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/** 1 年分の休日（日付順）と、そのデータの出どころ。 */
public final class Holidays {

  private final SortedMap<LocalDate, Holiday> byDate = new TreeMap<>();
  private final HolidaySource source;

  private Holidays(Collection<Holiday> holidays, HolidaySource source) {
    for (Holiday holiday : holidays) {
      if (byDate.putIfAbsent(holiday.date(), holiday) != null) {
        throw new IllegalArgumentException("duplicate holiday: " + holiday.date());
      }
    }
    this.source = source;
  }

  public static Holidays published(Collection<Holiday> holidays) {
    return new Holidays(holidays, HolidaySource.PUBLISHED);
  }

  public static Holidays calculated(Collection<Holiday> holidays) {
    return new Holidays(holidays, HolidaySource.CALCULATED);
  }

  public Optional<String> nameOf(LocalDate date) {
    return Optional.ofNullable(byDate.get(date)).map(Holiday::name);
  }

  public boolean contains(LocalDate date) {
    return byDate.containsKey(date);
  }

  public boolean isCalculated() {
    return source == HolidaySource.CALCULATED;
  }

  public int count() {
    return byDate.size();
  }

  public List<Holiday> asList() {
    return List.copyOf(byDate.values());
  }
}
