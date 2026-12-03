package com.example.toolbox.portal.presentation;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.toolbox.portal.application.PortalConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** ホーム画面の受け入れ条件（doc/features/portal/spec.md、year-calendar/spec.md AC-01）。 */
@WebMvcTest(HomeController.class)
@Import(PortalConfiguration.class)
class HomeControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void ac01_homeLinksToYearCalendar() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("href=\"/tools/year-calendar\"")))
        .andExpect(content().string(containsString("年間カレンダー")));
  }

  /** doc/features/json-formatter/spec.md AC-01 */
  @Test
  void ac01_homeLinksToJsonFormatter() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(content().string(containsString("href=\"/tools/json-formatter\"")))
        .andExpect(content().string(containsString("JSON 整形")));
  }

  @Test
  void acP03_homeHasNoToolListHeading() throws Exception {
    mockMvc
        .perform(get("/"))
        .andExpect(content().string(not(containsString("ツール一覧"))))
        .andExpect(content().string(containsString("class=\"tool-card\"")));
  }
}
