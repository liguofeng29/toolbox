package com.example.toolbox.shared;

import java.util.List;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

/**
 * 表示する言語を、ブラウザの言語設定（Accept-Language）だけで決める（doc/architecture.md「国際化の方針」）。
 *
 * <p>対応していない言語（例: フランス語）のときは日本語にする。
 */
@Configuration
public class LocaleConfiguration {

  @Bean(name = DispatcherServlet.LOCALE_RESOLVER_BEAN_NAME)
  public LocaleResolver localeResolver() {
    AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
    resolver.setSupportedLocales(List.of(Locale.JAPANESE, Locale.ENGLISH));
    resolver.setDefaultLocale(Locale.JAPANESE);
    return resolver;
  }
}
