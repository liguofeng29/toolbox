package com.example.toolbox.markdownexport.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** 貼り付けた Markdown の入力チェック（doc/features/markdown-export/spec.md AC-10）。 */
class MarkdownSourceTest {

  @Test
  void pastedMarkdownIsNamedMarkdown() {
    assertThat(MarkdownSource.pasted("# a").documentName()).isEqualTo("markdown");
  }

  @Test
  void ac10_blankInputIsEmpty() {
    assertThat(MarkdownSource.pasted(" \n\t").problem()).contains(InputProblem.EMPTY);
  }

  @Test
  void ac10_inputUpToMaxLengthIsAccepted() {
    String markdown = "a".repeat(MarkdownSource.MAX_LENGTH - 1) + "\n";

    assertThat(MarkdownSource.pasted(markdown).problem()).isEmpty();
  }

  @Test
  void ac10_inputOverMaxLengthIsTooLong() {
    String markdown = "a".repeat(MarkdownSource.MAX_LENGTH) + "\n";

    assertThat(MarkdownSource.pasted(markdown).problem()).contains(InputProblem.TOO_LONG);
  }

  @Test
  void ac10_emojiCountsAsOneCharacter() {
    String markdown = "😀".repeat(MarkdownSource.MAX_LENGTH);

    assertThat(MarkdownSource.pasted(markdown).problem()).isEmpty();
  }
}
