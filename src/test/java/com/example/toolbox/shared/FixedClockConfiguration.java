package com.example.toolbox.shared;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/** 「今日」を 2026-12-03（日本時間）に固定する。 */
@TestConfiguration
public class FixedClockConfiguration {

  public static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

  @Bean
  public Clock clock() {
    ZoneId tokyo = ZoneId.of("Asia/Tokyo");
    return Clock.fixed(TODAY.atStartOfDay(tokyo).toInstant(), tokyo);
  }
}
