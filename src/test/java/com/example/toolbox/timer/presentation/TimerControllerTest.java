package com.example.toolbox.timer.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.toolbox.shared.LocaleConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * タイマー画面の受け入れ条件（doc/features/timer/spec.md）。時間を数える動き（AC-03〜AC-11、v2 の AC-15〜AC-21）はブラウザの JavaScript
 * なので、ここでは画面の HTML だけを確かめる。
 */
@WebMvcTest(TimerController.class)
@Import(LocaleConfiguration.class)
class TimerControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void ac02_initialPageShowsThreeMinutesAndStartButton() throws Exception {
    String html = htmlOf(get("/tools/timer"));

    assertThat(html)
        .contains("<h1>タイマー</h1>")
        .contains("<p id=\"timer-display\" class=\"timer-display\" role=\"timer\">03:00</p>")
        .containsPattern("id=\"timer-minutes\"[^>]*max=\"99\"[^>]*value=\"3\"")
        .containsPattern("id=\"timer-seconds\"[^>]*max=\"59\"[^>]*value=\"0\"")
        .contains("<input type=\"checkbox\" id=\"timer-sound\" role=\"switch\" checked>")
        .contains("<button type=\"button\" id=\"timer-start\">スタート</button>")
        .contains("<button type=\"button\" id=\"timer-pause\" hidden>一時停止</button>")
        .contains("<button type=\"button\" id=\"timer-resume\" hidden>再開</button>")
        .contains("id=\"timer-reset\" class=\"secondary\" hidden>リセット</button>")
        .contains("<script src=\"/js/timer.js\"></script>");
  }

  @Test
  void ac02_presetButtonsForOneThreeFiveTenThirtyMinutes() throws Exception {
    String html = htmlOf(get("/tools/timer"));

    for (int minutes : TimerController.PRESET_MINUTES) {
      assertThat(html).contains("data-minutes=\"" + minutes + "\">" + minutes + " 分</button>");
    }
  }

  @Test
  void ac02_timerTabIsSelectedAndStopwatchPanelIsHidden() throws Exception {
    String html = normalizeSpaces(htmlOf(get("/tools/timer")));

    assertThat(html)
        .contains("<div class=\"timer-tabs\" role=\"tablist\">")
        .contains(
            "<button type=\"button\" role=\"tab\" id=\"tab-timer\" aria-controls=\"timer\""
                + " aria-selected=\"true\"> <span>タイマー</span>")
        .contains("id=\"tab-timer-alert\" class=\"timer-tab-alert\" title=\"時間です\" hidden>●</span>")
        .contains(
            "<button type=\"button\" role=\"tab\" id=\"tab-stopwatch\" aria-controls=\"stopwatch\""
                + " aria-selected=\"false\" tabindex=\"-1\">ストップウォッチ</button>")
        .contains(
            "<section id=\"timer\" class=\"timer\" role=\"tabpanel\" aria-labelledby=\"tab-timer\"")
        .contains(
            "<section id=\"stopwatch\" class=\"timer\" role=\"tabpanel\""
                + " aria-labelledby=\"tab-stopwatch\" hidden>");
  }

  @Test
  void ac15_stopwatchPanelShowsZeroAndStartButton() throws Exception {
    String html = normalizeSpaces(htmlOf(get("/tools/timer")));

    assertThat(html)
        .contains(
            "id=\"stopwatch-display\" class=\"timer-display stopwatch-display\" role=\"timer\">00:00.00</p>")
        .contains("<button type=\"button\" id=\"stopwatch-start\">スタート</button>")
        .contains("<button type=\"button\" id=\"stopwatch-stop\" hidden>ストップ</button>")
        .contains("<button type=\"button\" id=\"stopwatch-resume\" hidden>再開</button>")
        .contains("id=\"stopwatch-lap\" class=\"secondary\" hidden>ラップ</button>")
        .contains("id=\"stopwatch-reset\" class=\"secondary\" hidden>リセット</button>")
        .contains("<table id=\"stopwatch-laps\" class=\"stopwatch-laps\" hidden>")
        .contains(
            "<th scope=\"col\">No.</th> <th scope=\"col\">ラップ</th> <th scope=\"col\">経過時間</th>")
        .contains("<script src=\"/js/stopwatch.js\"></script>")
        .contains("<script src=\"/js/timer-tabs.js\"></script>");
  }

  @Test
  void ac22_englishBrowserShowsEnglishStopwatch() throws Exception {
    String html =
        normalizeSpaces(htmlOf(get("/tools/timer").header("Accept-Language", "en-US,en;q=0.9")));

    assertThat(html)
        .contains("aria-selected=\"true\"> <span>Timer</span>")
        .contains("title=\"Time’s up\" hidden>●</span>")
        .contains("tabindex=\"-1\">Stopwatch</button>")
        .contains("id=\"stopwatch-start\">Start</button>")
        .contains("id=\"stopwatch-stop\" hidden>Stop</button>")
        .contains("id=\"stopwatch-resume\" hidden>Resume</button>")
        .contains("hidden>Lap</button>")
        .contains("id=\"stopwatch-reset\" class=\"secondary\" hidden>Reset</button>")
        .contains(
            "<th scope=\"col\">No.</th> <th scope=\"col\">Lap</th> <th scope=\"col\">Total</th>");
  }

  @Test
  void ac10_inputErrorMessagesArePassedToJavaScript() throws Exception {
    assertThat(htmlOf(get("/tools/timer")))
        .contains("data-msg-finished=\"時間です\"")
        .contains("data-msg-empty=\"時間を設定してください\"")
        .contains("data-msg-out-of-range=\"分は 0〜99、秒は 0〜59 で入力してください\"");
  }

  @Test
  void ac12_englishBrowserShowsEnglishPage() throws Exception {
    String html = htmlOf(get("/tools/timer").header("Accept-Language", "en-US,en;q=0.9"));

    assertThat(html)
        .contains("<html lang=\"en\"")
        .contains("<title>Timer - Toolbox</title>")
        .contains("<h1>Timer</h1>")
        .contains("data-minutes=\"3\">3 min</button>")
        .contains("<span>Minutes</span>")
        .contains("<span>Seconds</span>")
        .contains("<span>Play sound</span>")
        .contains(">Start</button>")
        .contains(">Pause</button>")
        .contains(">Resume</button>")
        .contains(">Reset</button>")
        .contains("data-msg-finished=\"Time’s up\"")
        .contains("data-msg-empty=\"Please set a time\"");
  }

  @ParameterizedTest
  @ValueSource(strings = {"ja", "fr-FR"})
  void ac13_otherLanguagesShowJapanesePage(String acceptLanguage) throws Exception {
    assertThat(htmlOf(get("/tools/timer").header("Accept-Language", acceptLanguage)))
        .contains("<html lang=\"ja\"")
        .contains("<h1>タイマー</h1>");
  }

  private String htmlOf(MockHttpServletRequestBuilder request) throws Exception {
    return mockMvc.perform(request).andReturn().getResponse().getContentAsString();
  }

  /** Thymeleaf の出力にはテンプレートの改行が残るので、連続する空白を 1 つにする。 */
  private static String normalizeSpaces(String html) {
    return html.replaceAll("\\s+", " ");
  }
}
