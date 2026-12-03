package com.example.toolbox.calendar.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 和暦の表記（doc/features/year-calendar/spec.md v2.10 4 章「和暦」、AC-23）。 */
class JapaneseEraTest {

  @ParameterizedTest
  @CsvSource({
    "1955, 昭和30年",
    "1988, 昭和63年",
    "1989, 昭和64年・平成元年",
    "1990, 平成2年",
    "2018, 平成30年",
    "2019, 平成31年・令和元年",
    "2020, 令和2年",
    "2026, 令和8年",
    "2099, 令和81年"
  })
  void ac23_labelFollowsTheTableInTheSpec(int year, String expected) {
    assertThat(JapaneseEra.labelOf(year)).isEqualTo(expected);
  }

  @Test
  void firstFullYearOfShowaIsSupported() {
    assertThat(JapaneseEra.labelOf(1927)).isEqualTo("昭和2年");
  }

  /** 1926 年は大正 15 年でもあるが、大正は持たないので扱わない。 */
  @Test
  void yearsUsingTaishoAreRejected() {
    assertThatThrownBy(() -> JapaneseEra.labelOf(1926))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void calendarYearTellsItsJapaneseEraLabel() {
    assertThat(CalendarYear.of(2026).japaneseEraLabel()).isEqualTo("令和8年");
  }
}
