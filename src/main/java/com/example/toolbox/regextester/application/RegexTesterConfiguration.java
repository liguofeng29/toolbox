package com.example.toolbox.regextester.application;

import com.example.toolbox.regextester.domain.RegexTester;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 正規表現テスター機能の Bean を登録する。 */
@Configuration
public class RegexTesterConfiguration {

  @Bean
  public RegexTester regexTester() {
    return new RegexTester(System::nanoTime);
  }
}
