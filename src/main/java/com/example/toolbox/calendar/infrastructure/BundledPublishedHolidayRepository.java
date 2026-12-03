package com.example.toolbox.calendar.infrastructure;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

import com.example.toolbox.calendar.domain.CalendarYear;
import com.example.toolbox.calendar.domain.Holiday;
import com.example.toolbox.calendar.domain.Holidays;
import com.example.toolbox.calendar.domain.PublishedHolidayRepository;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;

/**
 * アプリに同梱した内閣府の祝日 CSV（設計書 5.1）。
 *
 * <p>起動時に一度だけ読み込み、年ごとにメモリに保持する。読めない場合は起動を失敗させる。
 */
@Repository
public class BundledPublishedHolidayRepository implements PublishedHolidayRepository {

  static final String CSV_PATH = "holidays/syukujitsu.csv";

  private static final Logger log =
      LoggerFactory.getLogger(BundledPublishedHolidayRepository.class);

  private final TreeMap<Integer, Holidays> holidaysByYear;

  public BundledPublishedHolidayRepository() {
    this(new ClassPathResource(CSV_PATH));
  }

  BundledPublishedHolidayRepository(Resource csv) {
    List<Holiday> holidays = read(csv);
    if (holidays.isEmpty()) {
      throw new IllegalStateException("holiday CSV has no rows: " + csv.getDescription());
    }
    this.holidaysByYear = groupByYear(holidays);
    log.info(
        "Loaded {} holidays ({}-{}) from {}",
        holidays.size(),
        holidaysByYear.firstKey(),
        holidaysByYear.lastKey(),
        csv.getDescription());
  }

  @Override
  public Optional<Holidays> findByYear(CalendarYear year) {
    return Optional.ofNullable(holidaysByYear.get(year.value()));
  }

  private static List<Holiday> read(Resource csv) {
    try (InputStream in = csv.getInputStream()) {
      return HolidayCsv.parse(in);
    } catch (IOException e) {
      throw new UncheckedIOException("cannot read holiday CSV: " + csv.getDescription(), e);
    }
  }

  private static TreeMap<Integer, Holidays> groupByYear(List<Holiday> holidays) {
    return holidays.stream()
        .collect(
            groupingBy(
                holiday -> holiday.date().getYear(),
                TreeMap::new,
                collectingAndThen(toList(), Holidays::published)));
  }
}
