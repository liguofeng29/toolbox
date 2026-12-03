package com.example.toolbox.qrcode.infrastructure;

import com.example.toolbox.qrcode.domain.PngImage;
import com.example.toolbox.qrcode.domain.QrCodeGenerator;
import com.example.toolbox.qrcode.domain.QrCodeResult;
import com.example.toolbox.qrcode.domain.QrProblem;
import com.example.toolbox.qrcode.domain.QrSize;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.imageio.ImageIO;

/** ZXing で QR コードを作り、PNG にする。 */
public class ZxingQrCodeGenerator implements QrCodeGenerator {

  private static final int BLACK = 0x000000;
  private static final int WHITE = 0xFFFFFF;

  /** 文字は UTF-8、誤り訂正レベルは M、余白（クワイエットゾーン）は QR コードの規格どおり 4 セル。 */
  private static final Map<EncodeHintType, Object> HINTS =
      Map.of(
          EncodeHintType.CHARACTER_SET,
          StandardCharsets.UTF_8.name(),
          EncodeHintType.ERROR_CORRECTION,
          ErrorCorrectionLevel.M,
          EncodeHintType.MARGIN,
          4);

  @Override
  public QrCodeResult generate(String text, QrSize size) {
    try {
      BitMatrix matrix =
          new QRCodeWriter()
              .encode(text, BarcodeFormat.QR_CODE, size.pixels(), size.pixels(), HINTS);
      return new QrCodeResult.Generated(toPng(matrix));
    } catch (WriterException e) {
      // ZXing は、内容が QR コードに入りきらないときに WriterException を投げる
      return new QrCodeResult.Rejected(QrProblem.DOES_NOT_FIT);
    }
  }

  private static PngImage toPng(BitMatrix matrix) {
    BufferedImage image =
        new BufferedImage(matrix.getWidth(), matrix.getHeight(), BufferedImage.TYPE_INT_RGB);
    for (int x = 0; x < matrix.getWidth(); x++) {
      for (int y = 0; y < matrix.getHeight(); y++) {
        image.setRGB(x, y, matrix.get(x, y) ? BLACK : WHITE);
      }
    }
    ByteArrayOutputStream png = new ByteArrayOutputStream();
    try {
      ImageIO.write(image, "png", png);
    } catch (IOException e) {
      // メモリ上への書き込みなので、通常は起きない
      throw new UncheckedIOException("failed to write QR code as PNG", e);
    }
    return new PngImage(png.toByteArray());
  }
}
