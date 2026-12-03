package com.example.toolbox.jsonformatter.application;

import com.example.toolbox.jsonformatter.domain.JsonFormatter;
import com.example.toolbox.jsonformatter.infrastructure.JacksonJsonFormatter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** JSON 整形機能の Bean を登録する。 */
@Configuration
public class JsonFormatterConfiguration {

  @Bean
  public JsonFormatter jsonFormatter() {
    return new JacksonJsonFormatter();
  }
}
