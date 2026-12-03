package com.example.toolbox.calendar.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CalendarYearTest {

  @Test
  void acceptsSupportedRange() {
    assertThat(CalendarYear.of(1955).value()).isEqualTo(1955);
    assertThat(CalendarYear.of(2099).value()).isEqualTo(2099);
  }

  @Test
  void rejectsOutOfRange() {
    assertThatThrownBy(() -> CalendarYear.of(1954)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> CalendarYear.of(2100)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void parseReturnsEmptyForInvalidText() {
    assertThat(CalendarYear.parse("2030")).contains(CalendarYear.of(2030));
    assertThat(CalendarYear.parse(" 2030 ")).contains(CalendarYear.of(2030));
    assertThat(CalendarYear.parse(null)).isEmpty();
    assertThat(CalendarYear.parse("")).isEmpty();
    assertThat(CalendarYear.parse("abc")).isEmpty();
    assertThat(CalendarYear.parse("1954")).isEmpty();
    assertThat(CalendarYear.parse("2100")).isEmpty();
  }

  @Test
  void previousAndNextAreLimitedAtBoundaries() {
    assertThat(CalendarYear.of(1955).hasPrevious()).isFalse();
    assertThat(CalendarYear.of(1955).hasNext()).isTrue();
    assertThat(CalendarYear.of(2099).hasNext()).isFalse();
    assertThat(CalendarYear.of(2026).previous()).isEqualTo(CalendarYear.of(2025));
    assertThat(CalendarYear.of(2026).next()).isEqualTo(CalendarYear.of(2027));
  }
}
