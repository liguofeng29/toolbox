package com.example.toolbox.qrcode;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.ChecksumException;
import com.google.zxing.DecodeHintType;
import com.google.zxing.FormatException;
import com.google.zxing.NotFoundException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;

/** テスト用: 生成した PNG を読み取り、QR コードの中身と画像の大きさを返す。 */
public final class QrCodeReader {

  private QrCodeReader() {}

  public static String decode(byte[] png) {
    BufferedImage image = read(png);
    BinaryBitmap bitmap =
        new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
    try {
      return new QRCodeReader()
          .decode(bitmap, Map.of(DecodeHintType.CHARACTER_SET, "UTF-8"))
          .getText();
    } catch (NotFoundException | ChecksumException | FormatException e) {
      throw new AssertionError("QR コードを読み取れない", e);
    }
  }

  public static int width(byte[] png) {
    return read(png).getWidth();
  }

  public static int height(byte[] png) {
    return read(png).getHeight();
  }

  private static BufferedImage read(byte[] png) {
    try {
      BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
      if (image == null) {
        throw new AssertionError("PNG として読めない");
      }
      return image;
    } catch (IOException e) {
      throw new AssertionError("PNG として読めない", e);
    }
  }
}
