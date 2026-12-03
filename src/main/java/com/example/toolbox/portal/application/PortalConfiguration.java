package com.example.toolbox.portal.application;

import com.example.toolbox.portal.domain.ToolCatalog;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** ポータル機能のドメインオブジェクトを Bean として登録する。 */
@Configuration
public class PortalConfiguration {

  @Bean
  public ToolCatalog toolCatalog() {
    return ToolCatalog.standard();
  }
}
