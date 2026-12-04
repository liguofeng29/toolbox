package com.example.toolbox.portal.domain;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * このサービスが使っている、サードパーティのソフトウェア（1 つのプロジェクト）。
 *
 * @param name プロジェクトの名前（例: Spring Boot）
 * @param url 公式サイト
 * @param license ライセンスの種類（SPDX の表記。例: {@code Apache-2.0}）
 * @param artifacts このプロジェクトの jar（{@code グループ:成果物}）。同梱のフォントなど、jar でないものは空
 */
public record ThirdPartyComponent(
    ComponentKind kind, String name, String url, String license, Set<String> artifacts) {

  public ThirdPartyComponent {
    Objects.requireNonNull(kind, "kind");
    requireText(name, "name");
    requireText(url, "url");
    requireText(license, "license");
    artifacts = Set.copyOf(artifacts);
  }

  /** ライセンスの表記を区切ったもの（画面で ID ごとにリンクにするため）。 */
  public List<LicenseTerm> licenseTerms() {
    return LicenseTerm.split(license);
  }

  private static void requireText(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(field + " must not be blank");
    }
  }
}
