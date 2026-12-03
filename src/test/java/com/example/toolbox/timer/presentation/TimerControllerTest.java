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
 * タイマー画面の受け入れ条件（doc/features/timer/spec.md）。時間を数える動き（AC-03〜AC-11）はブラウザの JavaScript なので、ここでは画面の HTML
 * だけを確かめる。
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
}
