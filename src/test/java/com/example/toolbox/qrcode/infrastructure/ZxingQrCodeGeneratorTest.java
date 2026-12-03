package com.example.toolbox.qrcode.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.toolbox.qrcode.QrCodeReader;
import com.example.toolbox.qrcode.domain.QrCodeResult;
import com.example.toolbox.qrcode.domain.QrProblem;
import com.example.toolbox.qrcode.domain.QrSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** QR コードの生成（doc/features/qr-code/spec.md）。生成した画像を読み取り直して確かめる。 */
class ZxingQrCodeGeneratorTest {

  private final ZxingQrCodeGenerator generator = new ZxingQrCodeGenerator();

  @Test
  void ac03_urlCanBeReadBack() {
    byte[] png = png("https://example.com/", QrSize.DEFAULT);

    assertThat(QrCodeReader.decode(png)).isEqualTo("https://example.com/");
  }

  @Test
  void ac04_japaneseCanBeReadBack() {
    byte[] png = png("こんにちは、世界", QrSize.DEFAULT);

    assertThat(QrCodeReader.decode(png)).isEqualTo("こんにちは、世界");
  }

  @ParameterizedTest
  @CsvSource({"SMALL, 200", "MEDIUM, 300", "LARGE, 500"})
  void ac05_imageHasTheSelectedSize(QrSize size, int pixels) {
    byte[] png = png("https://example.com/", size);

    assertThat(QrCodeReader.width(png)).isEqualTo(pixels);
    assertThat(QrCodeReader.height(png)).isEqualTo(pixels);
  }

  @Test
  void ac05_longContentStillFitsInTheSmallSize() {
    String text = "a".repeat(1_000);

    assertThat(QrCodeReader.decode(png(text, QrSize.SMALL))).isEqualTo(text);
  }

  @Test
  void ac08b_contentThatDoesNotFitIsRejected() {
    QrCodeResult result = generator.generate("あ".repeat(900), QrSize.DEFAULT);

    assertThat(result).isEqualTo(new QrCodeResult.Rejected(QrProblem.DOES_NOT_FIT));
  }

  private byte[] png(String text, QrSize size) {
    QrCodeResult result = generator.generate(text, size);
    assertThat(result).isInstanceOf(QrCodeResult.Generated.class);
    return ((QrCodeResult.Generated) result).image().bytes();
  }
}
