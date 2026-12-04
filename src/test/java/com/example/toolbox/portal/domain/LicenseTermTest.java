package com.example.toolbox.portal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** ライセンスの表記の区切り（doc/features/portal/spec.md v1.3 AC-P15）。 */
class LicenseTermTest {

  @Test
  void singleLicenseIsOneId() {
    List<LicenseTerm> terms = LicenseTerm.split("Apache-2.0");

    assertThat(terms).extracting(LicenseTerm::text).containsExactly("Apache-2.0");
    assertThat(terms.get(0).isLicenseId()).isTrue();
    assertThat(terms.get(0).spdxUrl()).isEqualTo("https://spdx.org/licenses/Apache-2.0.html");
  }

  @Test
  void operatorsAreNotLicenseIds() {
    List<LicenseTerm> terms =
        LicenseTerm.split("EPL-2.0 OR GPL-2.0-only WITH Classpath-exception-2.0");

    assertThat(terms)
        .extracting(LicenseTerm::text)
        .containsExactly("EPL-2.0", "OR", "GPL-2.0-only", "WITH", "Classpath-exception-2.0");
    assertThat(terms)
        .extracting(LicenseTerm::isLicenseId)
        .containsExactly(true, false, true, false, true);
  }
}
