package com.example.toolbox.markdownexport.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** 選んだファイルの読み込み（doc/features/markdown-export/spec.md AC-07・AC-10）。 */
class MarkdownFileTest {

  @Test
  void ac07_documentNameIsFileNameWithoutExtension() {
    assertThat(file("memo.md", "# a").toSource().documentName()).isEqualTo("memo");
    assertThat(file("議事録.v2.markdown", "# a").toSource().documentName()).isEqualTo("議事録.v2");
    assertThat(file("README", "# a").toSource().documentName()).isEqualTo("README");
  }

  @Test
  void ac07_folderSentByBrowserIsIgnored() {
    assertThat(file("C:\\Users\\someone\\memo.md", "# a").toSource().documentName())
        .isEqualTo("memo");
    assertThat(file("docs/memo.md", "# a").toSource().documentName()).isEqualTo("memo");
  }

  @Test
  void ac07_utf8ContentIsRead() {
    assertThat(file("memo.md", "# 日本語").toSource().markdown()).isEqualTo("# 日本語");
  }

  @Test
  void byteOrderMarkIsRemoved() {
    assertThat(file("memo.md", "\uFEFF# a").toSource().markdown()).isEqualTo("# a");
  }

  @Test
  void ac10_shiftJisFileIsNotUtf8() {
    byte[] shiftJis = "# 日本語".getBytes(Charset.forName("Shift_JIS"));

    assertThat(new MarkdownFile("memo.md", shiftJis).problem()).contains(InputProblem.NOT_UTF8);
  }

  @Test
  void ac10_fileOverOneMegabyteIsTooLong() {
    byte[] content = new byte[MarkdownFile.MAX_BYTES + 1];

    assertThat(new MarkdownFile("memo.md", content).problem()).contains(InputProblem.TOO_LONG);
  }

  @Test
  void readableFileHasNoProblem() {
    assertThat(file("memo.md", "# a").problem()).isEmpty();
  }

  private static MarkdownFile file(String name, String content) {
    return new MarkdownFile(name, content.getBytes(StandardCharsets.UTF_8));
  }
}
