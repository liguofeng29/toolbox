package com.example.toolbox.regextester.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * 一致の一覧。数が多いときは、画面に出すのは最初の {@link RegexTester#MAX_SHOWN_MATCHES} 件だけにする。
 *
 * @param shown 画面に出す一致（先頭から順）
 * @param totalCount 一致の総数（画面に出さない分も含む）
 */
public record RegexMatches(List<RegexMatch> shown, int totalCount) {

  public RegexMatches {
    shown = List.copyOf(shown);
  }

  public boolean isEmpty() {
    return totalCount == 0;
  }

  /** 一致の数が多すぎて、一部だけを出しているか。 */
  public boolean isTruncated() {
    return shown.size() < totalCount;
  }

  /** 強調表示のために、文章を「一致した部分」と「それ以外」に区切る。長さ 0 の一致は区切らない。 */
  public List<TextSegment> segmentsOf(String text) {
    List<TextSegment> segments = new ArrayList<>();
    int position = 0;
    for (RegexMatch match : shown) {
      if (match.isEmpty()) {
        continue;
      }
      if (position < match.start()) {
        segments.add(new TextSegment(text.substring(position, match.start()), false));
      }
      segments.add(new TextSegment(match.text(), true));
      position = match.end();
    }
    if (position < text.length()) {
      segments.add(new TextSegment(text.substring(position), false));
    }
    return segments;
  }
}
