package com.example.toolbox.shared;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 現在時刻の取得元。日本向けサービスのため日本時間で固定する。 */
@Configuration
public class ClockConfiguration {

  @Bean
  public Clock clock() {
    return Clock.system(ZoneId.of("Asia/Tokyo"));
  }
}
