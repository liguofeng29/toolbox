package com.example.toolbox.calendar.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.toolbox.calendar.application.CalendarConfiguration;
import com.example.toolbox.calendar.application.YearCalendarService;
import com.example.toolbox.calendar.infrastructure.BundledPublishedHolidayRepository;
import com.example.toolbox.shared.FixedClockConfiguration;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** 年間カレンダー画面の受け入れ条件（doc/features/year-calendar/spec.md 7 章）。今日は 2026-12-03。 */
@WebMvcTest(YearCalendarController.class)
@Import({
  YearCalendarService.class,
  CalendarConfiguration.class,
  BundledPublishedHolidayRepository.class,
  FixedClockConfiguration.class
})
class YearCalendarControllerTest {

  private static final String PATH = "/tools/year-calendar";
  private static final String CALCULATED_NOTE = "年の祝日は内閣府の公表データにないため";

  @Autowired private MockMvc mockMvc;

  /** 画面の HTML を返す。テンプレートの改行に左右されないよう、空白をまとめておく。 */
  private String html(String query) throws Exception {
    return mockMvc
        .perform(get(PATH + query))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsString()
        .replaceAll("\\s+", " ");
  }

  private static int count(String text, String part) {
    return text.split(Pattern.quote(part), -1).length - 1;
  }

  @Test
  void ac02_showsCurrentYearWithoutParameter() throws Exception {
    String html = html("");

    assertThat(html).contains("<h1>2026年（令和8年）</h1>");
    assertThat(count(html, "<section class=\"month\">")).isEqualTo(12);
    assertThat(html).doesNotContain("role=\"alert\"");
  }

  @Test
  void ac03_showsTodayNextToHeading() throws Exception {
    assertThat(html("?year=2030"))
        .contains(
            "<h1>2030年（令和12年）</h1>" + " <p class=\"today-label no-print\">今日: 2026年12月3日（木）</p>");
  }

  @Test
  void ac04_yearInputSubmitsToCalendarWithCurrentValue() throws Exception {
    String html = html("?year=2030");

    assertThat(html)
        .contains("<h1>2030年（令和12年）</h1>")
        .contains(
            "<form class=\"year-form\" role=\"group\" method=\"get\""
                + " action=\"/tools/year-calendar\">")
        .containsPattern(
            "type=\"number\" name=\"year\"[^>]* min=\"1955\" max=\"2099\" value=\"2030\"")
        .contains("<button type=\"submit\">表示</button>");
  }

  @Test
  void ac05_linksToPreviousAndNextYearAndDisablesThisYear() throws Exception {
    assertThat(html("?year=2026"))
        .contains("href=\"/tools/year-calendar?year=2025\"")
        .contains("href=\"/tools/year-calendar?year=2027\"")
        .containsPattern(disabledButton("this-year"));
    assertThat(html("?year=2030"))
        .containsPattern("id=\"this-year\" role=\"button\"[^>]* href=\"/tools/year-calendar\"");
  }

  @Test
  void ac06_disablesNavigationAtBoundaries() throws Exception {
    assertThat(html("?year=1955")).containsPattern(disabledButton("prev-year"));
    assertThat(html("?year=2099")).containsPattern(disabledButton("next-year"));
  }

  /** 無効なボタン（{@code <button id="..." ... disabled>}）に一致する正規表現。 */
  private static String disabledButton(String id) {
    return "<button id=\"" + id + "\" type=\"button\"[^>]* disabled>";
  }

  @ParameterizedTest
  @ValueSource(strings = {"1954", "2100", "abc"})
  void ac07_invalidYearFallsBackToCurrentYearWithMessage(String year) throws Exception {
    assertThat(html("?year=" + year))
        .contains("<h1>2026年（令和8年）</h1>")
        .contains("1955〜2099年の範囲で指定してください");
  }

  @Test
  void ac08_marksDayTypes() throws Exception {
    String html = html("?year=2026");

    assertThat(html)
        .contains("class=\"day day-holiday\"")
        .contains("class=\"day day-sunday\"")
        .contains("class=\"day day-saturday\"")
        .contains("class=\"day day-weekday\"");
    assertThat(count(html, "class=\"day day-holiday\"")).isEqualTo(18);
  }

  @Test
  void ac09_showsHolidayNameBelowDate() throws Exception {
    assertThat(html("?year=2026"))
        .contains(
            "class=\"day day-holiday\" title=\"元日\"> <span class=\"day-number\">1</span>"
                + " <span class=\"holiday-name\">元日</span>");
  }

  @Test
  void ac10_marksOnlyToday() throws Exception {
    assertThat(count(html("?year=2026"), " today\"")).isEqualTo(1);
    assertThat(html("?year=2026"))
        .contains("class=\"day day-weekday today\"> <span class=\"day-number\">3</span>");
    assertThat(count(html("?year=2025"), " today\"")).isZero();
  }

  @Test
  void ac11_listsPublishedHolidaysOf2026InOrder() throws Exception {
    assertThat(html("?year=2026"))
        .contains("祝日一覧（18日）")
        .containsSubsequence(
            "1/1", "（木）", "元日", "1/12", "（月）", "成人の日", "5/6", "（水）", "休日", "9/22", "（火）", "休日",
            "11/23", "（月）", "勤労感謝の日");
  }

  @Test
  void ac11b_holidayListIsTableWithSeparateDateAndDayOfWeekColumns() throws Exception {
    assertThat(html("?year=2026"))
        .contains("<table class=\"holiday-table\">")
        .contains(
            "<td class=\"holiday-month-day\">1/1</td>"
                + " <td class=\"holiday-day-of-week\">（木）</td>"
                + " <td class=\"holiday-title\">元日</td>")
        .contains(
            "<td class=\"holiday-month-day\">11/23</td>"
                + " <td class=\"holiday-day-of-week\">（月）</td>"
                + " <td class=\"holiday-title\">勤労感謝の日</td>");
  }

  @Test
  void ac12_usesPublishedDataForPastYearWithoutNote() throws Exception {
    assertThat(html("?year=1966")).contains("title=\"体育の日\"").doesNotContain(CALCULATED_NOTE);
  }

  @Test
  void ac13_showsCalculatedHolidaysWithNoteAboveHolidayList() throws Exception {
    String html = html("?year=2028");

    assertThat(html).contains("title=\"成人の日\"");
    assertThat(html)
        .containsSubsequence(
            "<aside class=\"holiday-panel no-print\">", "※ 2028" + CALCULATED_NOTE, "祝日一覧（16日）");
    assertThat(html("?year=2027")).doesNotContain(CALCULATED_NOTE);
  }

  @Test
  void ac14_showsSourceWithLinkAtEndOfHolidayList() throws Exception {
    String source =
        "内閣府「<a href=\"https://www8.cao.go.jp/chosei/shukujitsu/gaiyou.html\""
            + " target=\"_blank\" rel=\"noopener\">国民の祝日について</a>」で公開されている情報に基づく";

    for (String year : new String[] {"2026", "2028"}) {
      assertThat(html("?year=" + year))
          .containsSubsequence(
              "<aside class=\"holiday-panel no-print\">", "祝日一覧", "</table>", source);
    }
  }

  @Test
  void ac16b_printsNoteAndSourceBelowCalendar() throws Exception {
    assertThat(html("?year=2028"))
        .containsSubsequence(
            "<div class=\"print-only\">", "※ 2028" + CALCULATED_NOTE, "で公開されている情報に基づく");
    assertThat(html("?year=2026")).contains("<div class=\"print-only\"> <p class=\"source\"> 内閣府「");
  }

  /** モーダルの開閉そのものはブラウザでの手動確認。ここではボタンとモーダルの中身を確かめる。 */
  @Test
  void ac18_phoneButtonOpensModalWithSameHolidayList() throws Exception {
    assertThat(html("?year=2026"))
        .contains(
            "<button type=\"button\" id=\"open-holiday-dialog\" class=\"phone-only\""
                + " onclick=\"document.getElementById('holiday-dialog').showModal()\""
                + ">祝日一覧（18日）</button>")
        .containsSubsequence(
            "<dialog id=\"holiday-dialog\" class=\"no-print\">",
            "aria-label=\"閉じる\"",
            "祝日一覧（18日）",
            "<td class=\"holiday-title\">勤労感謝の日</td>",
            "で公開されている情報に基づく",
            "</dialog>");
    assertThat(html("?year=2028"))
        .containsSubsequence(
            "<dialog id=\"holiday-dialog\"", "※ 2028" + CALCULATED_NOTE, "</dialog>");
  }

  @Test
  void ac19_printButtonIsHiddenOnPhone() throws Exception {
    // スマホ幅で隠す CSS クラス（not-phone）が付いていること。実際の表示は手動で確認する
    assertThat(html("?year=2026"))
        .contains(
            "<button type=\"button\" id=\"print-button\" class=\"outline secondary not-phone\""
                + " onclick=\"window.print()\">印刷</button>");
  }

  /** v2.10: 見出しに和暦を付ける。元号が変わる年は両方、1 年目は「元年」。 */
  @ParameterizedTest
  @CsvSource({
    "1955, 1955年（昭和30年）",
    "1989, 1989年（昭和64年・平成元年）",
    "2019, 2019年（平成31年・令和元年）",
    "2020, 2020年（令和2年）",
    "2099, 2099年（令和81年）"
  })
  void ac23_headingShowsJapaneseEra(int year, String heading) throws Exception {
    assertThat(html("?year=" + year)).contains("<h1>" + heading + "</h1>");
  }
}
