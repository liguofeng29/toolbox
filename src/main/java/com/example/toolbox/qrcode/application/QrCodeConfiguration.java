package com.example.toolbox.qrcode.application;

import com.example.toolbox.qrcode.domain.QrCodeGenerator;
import com.example.toolbox.qrcode.infrastructure.ZxingQrCodeGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** QR コード生成機能の Bean を登録する。 */
@Configuration
public class QrCodeConfiguration {

  @Bean
  public QrCodeGenerator qrCodeGenerator() {
    return new ZxingQrCodeGenerator();
  }
}
