package com.example.toolbox.portal.application;

import com.example.toolbox.portal.domain.ThirdPartyComponents;
import com.example.toolbox.portal.domain.ToolCatalog;
import com.example.toolbox.portal.infrastructure.BundledThirdPartyComponentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** ポータル機能のドメインオブジェクトを Bean として登録する。 */
@Configuration
public class PortalConfiguration {

  private static final Logger log = LoggerFactory.getLogger(PortalConfiguration.class);

  @Bean
  public ToolCatalog toolCatalog() {
    return ToolCatalog.standard();
  }

  /** 一覧は変わらないので、起動時に 1 回だけ読む。 */
  @Bean
  public ThirdPartyComponents thirdPartyComponents() {
    ThirdPartyComponents components = new BundledThirdPartyComponentRepository().findAll();
    log.info("loaded {} third-party components", components.size());
    return components;
  }
}
