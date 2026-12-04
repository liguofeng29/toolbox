package com.example.toolbox.portal.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * ライセンスの表記（SPDX の式。例: {@code EPL-2.0 OR LGPL-2.1-only}）を区切った 1 語。
 *
 * <p>ライセンスや例外の ID（{@code EPL-2.0}）と、区切りの語（{@code OR}・{@code AND}・{@code WITH}）がある。画面では ID
 * だけを全文のページへのリンクにする。
 */
public record LicenseTerm(String text) {

  private static final Set<String> OPERATORS = Set.of("OR", "AND", "WITH");
  private static final String SPDX_PAGE = "https://spdx.org/licenses/%s.html";

  /** 式を空白で区切る。式の中の括弧は使っていないので扱わない。 */
  static List<LicenseTerm> split(String expression) {
    return Arrays.stream(expression.trim().split(" +")).map(LicenseTerm::new).toList();
  }

  /** ライセンスや例外の ID か（区切りの語でないか）。 */
  public boolean isLicenseId() {
    return !OPERATORS.contains(text);
  }

  /** ライセンスの全文のページ（SPDX）。 */
  public String spdxUrl() {
    return SPDX_PAGE.formatted(text);
  }
}
