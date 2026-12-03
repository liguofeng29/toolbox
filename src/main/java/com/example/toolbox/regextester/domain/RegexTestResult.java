package com.example.toolbox.regextester.domain;

import com.example.toolbox.shared.ErrorPosition;
import java.time.Duration;
import java.util.Optional;

/** 判定の結果。 */
public sealed interface RegexTestResult {

  /** 一致を調べた（一致がなかった場合も含む）。 */
  record Tested(RegexMatches matches) implements RegexTestResult {}

  /**
   * 正規表現の書き方に誤りがある。
   *
   * @param description Java の英語のメッセージ（訳さずに「詳細」として出す）
   * @param position 誤りの場所。Java が場所を示さないときは空
   */
  record InvalidPattern(String description, Optional<ErrorPosition> position)
      implements RegexTestResult {}

  /** 判定に時間がかかりすぎたため、打ち切った。 */
  record TimedOut(Duration limit) implements RegexTestResult {}

  /** 入力の不備のため、判定しなかった。 */
  record Rejected(RegexProblem problem) implements RegexTestResult {}
}
