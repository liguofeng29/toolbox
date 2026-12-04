package com.example.toolbox.portal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 共通ヘッダー・フッターの受け入れ条件（doc/features/portal/spec.md AC-P01・AC-P02・AC-P06・AC-P10・AC-P13・AC-P18・AC-P19）。
 */
@SpringBootTest
@AutoConfigureMockMvc
class CommonLayoutTest {

  @Autowired private MockMvc mockMvc;

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/",
        "/tools/year-calendar",
        "/tools/timer",
        "/tools/markdown-export",
        "/tools/json-formatter",
        "/tools/qr-code",
        "/tools/yaml-json",
        "/tools/regex-tester",
        "/licenses"
      })
  void acP01_acP02_acP06_acP10_acP13_acP19_everyPageHasCommonHeaderAndFooter(String path)
      throws Exception {
    String html =
        mockMvc
            .perform(get(path))
            .andReturn()
            .getResponse()
            .getContentAsString()
            .replaceAll("\\s+", " ");

    assertThat(html)
        .contains("<header class=\"site-header no-print\">")
        .contains("<a class=\"logo\" href=\"/\">")
        // AC-P18（v1.5）: ロゴ画像は 36px
        .contains(
            "<img class=\"logo-image\" src=\"/images/logo.png\" alt=\"\" width=\"36\" height=\"36\">")
        .contains("<strong>Toolbox</strong> </a>")
        // 出力時に Spring がバージョン付きの URL（/webjars/picocss__pico/2.1.1/...）に書き換える
        .containsPattern("href=\"/webjars/picocss__pico/[0-9.]+/css/pico.min.css\"")
        .contains("<footer class=\"site-footer no-print\">")
        // AC-P19（v1.6）: 保存しない旨 → 免責事項（AC-P10）→ © とライセンスへのリンク（AC-P13）の 3 段
        .containsSubsequence(
            "<p class=\"no-storage-notice\"><small>入力したデータは、サーバーに保存せず、ログにも残しません。</small></p>",
            "<p class=\"disclaimer\"><small>本サービスの利用により生じたいかなる損害についても、運営者は一切の責任を負いません。</small></p>",
            "<p class=\"footer-meta\"><small>© 2026 Toolbox ・ <a href=\"/licenses\">サードパーティのライセンス</a></small></p>");
  }

  @Test
  void picoCssIsServedWithoutVersionInUrl() throws Exception {
    mockMvc
        .perform(get("/webjars/picocss__pico/css/pico.min.css"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith("text/css"));
  }

  @Test
  void acP06_logoImageIsServedByApp() throws Exception {
    mockMvc
        .perform(get("/images/logo.png"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.IMAGE_PNG));
  }
}
