package com.example.toolbox.qrcode.application;

import com.example.toolbox.qrcode.domain.QrCodeGenerator;
import com.example.toolbox.qrcode.domain.QrCodeResult;
import com.example.toolbox.qrcode.domain.QrContent;
import com.example.toolbox.qrcode.domain.QrSize;
import org.springframework.stereotype.Service;

/**
 * QR コードを作るユースケース。
 *
 * <p>内容には Wi-Fi のパスワードなどが含まれることがあるので、ログに出さない（doc/features/qr-code/spec.md）。
 */
@Service
public class QrCodeService {

  private final QrCodeGenerator generator;

  public QrCodeService(QrCodeGenerator generator) {
    this.generator = generator;
  }

  public QrCodeResult generate(QrContent content, QrSize size) {
    return content
        .problem()
        .<QrCodeResult>map(QrCodeResult.Rejected::new)
        .orElseGet(() -> generator.generate(content.text(), size));
  }
}
