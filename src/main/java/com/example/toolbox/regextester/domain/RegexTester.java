package com.example.toolbox.regextester.domain;

import com.example.toolbox.shared.ErrorPosition;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** 正規表現が文章のどこに一致するかを調べる（Java の {@code java.util.regex}）。 */
public final class RegexTester {

  public static final Duration TIME_LIMIT = Duration.ofSeconds(1);
  public static final int MAX_SHOWN_MATCHES = 1_000;

  private final LongSupplier nanoTime;

  /**
   * @param nanoTime 経過時間を測る時計（通常は {@code System::nanoTime}。テストでは差し替える）
   */
  public RegexTester(LongSupplier nanoTime) {
    this.nanoTime = nanoTime;
  }

  /**
   * 一致を調べる。
   *
   * @param input 不備のない入力（{@link RegexInput#problem()} が空のもの）
   */
  public RegexTestResult test(RegexInput input) {
    Pattern pattern;
    try {
      pattern = Pattern.compile(input.pattern(), RegexOption.javaFlagsOf(input.options()));
    } catch (PatternSyntaxException e) {
      return invalidPattern(input.pattern(), e);
    }
    try {
      return new RegexTestResult.Tested(findAll(pattern, input.text()));
    } catch (DeadlineCharSequence.DeadlineExceededException e) {
      return new RegexTestResult.TimedOut(TIME_LIMIT);
    }
  }

  private RegexMatches findAll(Pattern pattern, String text) {
    long deadline = nanoTime.getAsLong() + TIME_LIMIT.toNanos();
    Matcher matcher = pattern.matcher(new DeadlineCharSequence(text, deadline, nanoTime));
    Map<Integer, String> groupNames = groupNamesOf(pattern);
    List<RegexMatch> shown = new ArrayList<>();
    int total = 0;
    while (matcher.find()) {
      total++;
      if (shown.size() < MAX_SHOWN_MATCHES) {
        shown.add(
            RegexMatch.of(text, matcher.start(), matcher.end(), groupsOf(matcher, groupNames)));
      }
    }
    return new RegexMatches(shown, total);
  }

  private static List<RegexGroup> groupsOf(Matcher matcher, Map<Integer, String> groupNames) {
    List<RegexGroup> groups = new ArrayList<>();
    for (int number = 1; number <= matcher.groupCount(); number++) {
      groups.add(
          new RegexGroup(
              number,
              Optional.ofNullable(groupNames.get(number)),
              Optional.ofNullable(matcher.group(number))));
    }
    return groups;
  }

  /** 番号から名前を引けるようにする（Java は名前から番号を引く形でしか持っていないため）。 */
  private static Map<Integer, String> groupNamesOf(Pattern pattern) {
    Map<Integer, String> names = new HashMap<>();
    pattern.namedGroups().forEach((name, number) -> names.put(number, name));
    return names;
  }

  /** Java の誤りの位置は 0 から数える（場所が分からないときは -1）。正規表現は 1 行なので 1 行目とする。 */
  private static RegexTestResult invalidPattern(String pattern, PatternSyntaxException e) {
    Optional<ErrorPosition> position =
        e.getIndex() < 0
            ? Optional.empty()
            : Optional.of(ErrorPosition.of(pattern, 1, e.getIndex() + 1));
    return new RegexTestResult.InvalidPattern(e.getDescription(), position);
  }
}
