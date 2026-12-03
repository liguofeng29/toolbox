package com.example.toolbox.regextester.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

/** 正規表現の判定（doc/features/regex-tester/spec.md）。 */
class RegexTesterTest {

  /** Java 21 でも判定に何秒もかかる組み合わせ。{@code (a+)+$} のような有名な例は、今の Java では最適化されて一瞬で終わるため使わない。 */
  private static final String SLOW_PATTERN = "(.*){20}x";

  private static final String SLOW_TEXT = "a".repeat(30);

  private final RegexTester tester = new RegexTester(System::nanoTime);

  @Test
  void ac03_matchesWithPositionsAndGroups() {
    RegexMatches matches = matches("(\\d{4})-(\\d{2})", "2026-12 と 2027-01");

    assertThat(matches.totalCount()).isEqualTo(2);
    RegexMatch first = matches.shown().get(0);
    assertThat(first.text()).isEqualTo("2026-12");
    assertThat(first.line()).isEqualTo(1);
    assertThat(first.column()).isEqualTo(1);
    assertThat(first.groups())
        .containsExactly(
            new RegexGroup(1, Optional.empty(), Optional.of("2026")),
            new RegexGroup(2, Optional.empty(), Optional.of("12")));
    assertThat(matches.shown().get(1).column()).isEqualTo(11);
  }

  @Test
  void ac03_segmentsSeparateMatchedParts() {
    String text = "2026-12 と 2027-01";

    assertThat(matches("\\d{4}-\\d{2}", text).segmentsOf(text))
        .containsExactly(
            new TextSegment("2026-12", true),
            new TextSegment(" と ", false),
            new TextSegment("2027-01", true));
  }

  @Test
  void ac04_namedGroupsHaveNames() {
    RegexGroup group = matches("(?<year>\\d{4})", "2026").shown().get(0).groups().get(0);

    assertThat(group.name()).contains("year");
    assertThat(group.label()).isEqualTo("1 (year)");
    assertThat(group.value()).contains("2026");
  }

  @Test
  void ac04_unmatchedOptionalGroupHasNoValue() {
    RegexGroup group = matches("a(b)?", "a").shown().get(0).groups().get(0);

    assertThat(group.value()).isEmpty();
  }

  @Test
  void ac05_noMatch() {
    assertThat(matches("xyz", "abc").isEmpty()).isTrue();
  }

  @Test
  void ac06_caseInsensitiveOption() {
    assertThat(matches("abc", "ABC").totalCount()).isZero();
    assertThat(matches("abc", "ABC", RegexOption.CASE_INSENSITIVE).totalCount()).isEqualTo(1);
  }

  @Test
  void ac07_multilineOptionAndLineNumbers() {
    assertThat(matches("^b", "a\nb").totalCount()).isZero();

    RegexMatch match = matches("^b", "a\nb", RegexOption.MULTILINE).shown().get(0);
    assertThat(match.line()).isEqualTo(2);
    assertThat(match.column()).isEqualTo(1);
  }

  @Test
  void ac08_dotallOption() {
    assertThat(matches("a.b", "a\nb").totalCount()).isZero();
    assertThat(matches("a.b", "a\nb", RegexOption.DOTALL).totalCount()).isEqualTo(1);
  }

  @Test
  void ac09_invalidPatternHasDescriptionAndPosition() {
    RegexTestResult result = tester.test(new RegexInput("(abc", "abc", Set.of()));

    assertThat(result).isInstanceOf(RegexTestResult.InvalidPattern.class);
    RegexTestResult.InvalidPattern invalid = (RegexTestResult.InvalidPattern) result;
    assertThat(invalid.description()).isNotBlank();
    assertThat(invalid.position()).isPresent();
    assertThat(invalid.position().get().excerpt()).isEqualTo("(abc");
  }

  @Test
  void ac10_slowRegexIsStoppedByTheDeadline() {
    // 時計を、読まれるたびに 0.1 秒進むものに差し替える（実際に 1 秒待たずに確かめるため）
    AtomicLong now = new AtomicLong();
    RegexTester fastClock = new RegexTester(() -> now.getAndAdd(100_000_000L));

    RegexTestResult result = fastClock.test(new RegexInput(SLOW_PATTERN, SLOW_TEXT, Set.of()));

    assertThat(result).isInstanceOf(RegexTestResult.TimedOut.class);
  }

  @Test
  void ac10_slowRegexIsStoppedWithinAboutOneSecondWithTheRealClock() {
    long start = System.nanoTime();

    RegexTestResult result = tester.test(new RegexInput(SLOW_PATTERN, SLOW_TEXT, Set.of()));

    assertThat(result).isInstanceOf(RegexTestResult.TimedOut.class);
    assertThat(System.nanoTime() - start).isLessThan(3_000_000_000L);
  }

  @Test
  void ac11_emptyMatchesAreListedButNotHighlighted() {
    RegexMatches matches = matches("a*", "baa");

    assertThat(matches.shown()).extracting(RegexMatch::text).containsExactly("", "aa", "");
    assertThat(matches.segmentsOf("baa"))
        .containsExactly(new TextSegment("b", false), new TextSegment("aa", true));
  }

  @Test
  void ac12_onlyTheFirst1000MatchesAreShown() {
    RegexMatches matches = matches(".", "x".repeat(2_000));

    assertThat(matches.totalCount()).isEqualTo(2_000);
    assertThat(matches.shown()).hasSize(1_000);
    assertThat(matches.isTruncated()).isTrue();
  }

  @Test
  void ac13_inputProblems() {
    assertThat(new RegexInput("", "x", Set.of()).problem()).contains(RegexProblem.EMPTY_PATTERN);
    assertThat(new RegexInput("a".repeat(1_001), "x", Set.of()).problem())
        .contains(RegexProblem.PATTERN_TOO_LONG);
    assertThat(new RegexInput("a", "x".repeat(16_385), Set.of()).problem())
        .contains(RegexProblem.TEXT_TOO_LONG);
    assertThat(new RegexInput("a".repeat(1_000), "x".repeat(16_384), Set.of()).problem()).isEmpty();
  }

  @Test
  void emptyTextIsAllowed() {
    assertThat(matches("^$", "").totalCount()).isEqualTo(1);
  }

  @Test
  void unknownOptionValuesAreIgnored() {
    assertThat(RegexOption.fromFormValues(List.of("DOTALL", "UNKNOWN")))
        .containsExactly(RegexOption.DOTALL);
  }

  private RegexMatches matches(String pattern, String text, RegexOption... options) {
    RegexTestResult result = tester.test(new RegexInput(pattern, text, Set.of(options)));
    assertThat(result).isInstanceOf(RegexTestResult.Tested.class);
    return ((RegexTestResult.Tested) result).matches();
  }
}
