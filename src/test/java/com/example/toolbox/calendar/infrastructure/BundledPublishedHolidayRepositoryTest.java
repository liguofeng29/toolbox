package com.example.toolbox.calendar.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.toolbox.calendar.domain.CalendarYear;
import com.example.toolbox.calendar.domain.Holidays;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.io.ByteArrayResource;

/** 実際に同梱している CSV（2026-12-03 取得、1955〜2027 年）を読んで確かめる。 */
@ExtendWith(OutputCaptureExtension.class)
class BundledPublishedHolidayRepositoryTest {

  private final BundledPublishedHolidayRepository repository =
      new BundledPublishedHolidayRepository();

  @Test
  void ac11_holidaysOf2026AreTheEighteenPublishedDays() {
    Holidays holidays = repository.findByYear(CalendarYear.of(2026)).orElseThrow();

    assertThat(holidays.isCalculated()).isFalse();
    assertThat(holidays.count()).isEqualTo(18);
    assertThat(holidays.nameOf(LocalDate.of(2026, 5, 6))).contains("休日");
    assertThat(holidays.nameOf(LocalDate.of(2026, 9, 22))).contains("休日");
  }

  @Test
  void ac12_usesPublishedDataForPastYears() {
    Holidays holidays = repository.findByYear(CalendarYear.of(1966)).orElseThrow();

    assertThat(holidays.nameOf(LocalDate.of(1966, 10, 10))).contains("体育の日");
  }

  @Test
  void ac13_yearsAfterLastPublishedYearAreNotFound() {
    assertThat(repository.findByYear(CalendarYear.of(2027))).isPresent();
    assertThat(repository.findByYear(CalendarYear.of(2028))).isEmpty();
  }

  @Test
  void ac15_logsCountAndRangeOnLoad(CapturedOutput output) {
    new BundledPublishedHolidayRepository();

    assertThat(output).contains("INFO").containsPattern("Loaded \\d+ holidays \\(1955-2027\\)");
  }

  @Test
  void failsWhenCsvHasNoRows() {
    ByteArrayResource headerOnly =
        new ByteArrayResource(HolidayCsv.HEADER.getBytes(HolidayCsv.CHARSET));

    assertThatThrownBy(() -> new BundledPublishedHolidayRepository(headerOnly))
        .isInstanceOf(IllegalStateException.class);
  }
}
