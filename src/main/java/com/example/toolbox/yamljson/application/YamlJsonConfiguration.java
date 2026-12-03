package com.example.toolbox.yamljson.application;

import com.example.toolbox.yamljson.domain.YamlJsonConverter;
import com.example.toolbox.yamljson.infrastructure.JacksonYamlJsonConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** YAML ⇔ JSON 変換機能の Bean を登録する。 */
@Configuration
public class YamlJsonConfiguration {

  @Bean
  public YamlJsonConverter yamlJsonConverter() {
    return new JacksonYamlJsonConverter();
  }
}
