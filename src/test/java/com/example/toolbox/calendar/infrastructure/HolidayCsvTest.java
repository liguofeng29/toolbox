package com.example.toolbox.calendar.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.toolbox.calendar.domain.Holiday;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class HolidayCsvTest {

  /** 内閣府 CSV と同じ Shift_JIS・CRLF のデータを作る。 */
  private static InputStream csv(String... lines) {
    return new ByteArrayInputStream(String.join("\r\n", lines).getBytes(HolidayCsv.CHARSET));
  }

  @Test
  void parsesShiftJisRows() {
    List<Holiday> holidays =
        HolidayCsv.parse(csv(HolidayCsv.HEADER, "2026/1/1,元日", "2026/5/6,休日", ""));

    assertThat(holidays)
        .containsExactly(
            new Holiday(LocalDate.of(2026, 1, 1), "元日"),
            new Holiday(LocalDate.of(2026, 5, 6), "休日"));
  }

  @Test
  void rejectsUnexpectedHeader() {
    assertThatThrownBy(() -> HolidayCsv.parse(csv("date,name", "2026/1/1,元日")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("header");
  }

  @Test
  void rejectsInvalidRowWithLineNumber() {
    assertThatThrownBy(() -> HolidayCsv.parse(csv(HolidayCsv.HEADER, "2026/1/1,元日", "2026/13/1,x")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("line 3");
    assertThatThrownBy(() -> HolidayCsv.parse(csv(HolidayCsv.HEADER, "2026/1/1")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("line 2");
  }
}
