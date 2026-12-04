package com.example.toolbox.portal.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.toolbox.portal.domain.ComponentKind;
import com.example.toolbox.portal.domain.ThirdPartyComponent;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** 一覧の CSV の読み込み（doc/features/portal/spec.md v1.3）。 */
class BundledThirdPartyComponentRepositoryTest {

  @Test
  void parsesRowsWithSpaceSeparatedArtifacts() throws Exception {
    List<ThirdPartyComponent> components =
        BundledThirdPartyComponentRepository.parse(
            csv(
                BundledThirdPartyComponentRepository.HEADER,
                "LIBRARY,Spring Boot,https://spring.io/,Apache-2.0,a:b  a:c",
                "FONT_AND_CSS,Noto Sans JP,https://fonts.google.com/,OFL-1.1,"));

    assertThat(components.get(0))
        .isEqualTo(
            new ThirdPartyComponent(
                ComponentKind.LIBRARY,
                "Spring Boot",
                "https://spring.io/",
                "Apache-2.0",
                Set.of("a:b", "a:c")));
    assertThat(components.get(1).artifacts()).isEmpty();
  }

  @Test
  void rowWithWrongColumnCountIsRejectedWithLineNumber() {
    assertThatThrownBy(() ->
            BundledThirdPartyComponentRepository.parse(
                csv(BundledThirdPartyComponentRepository.HEADER, "LIBRARY,名前だけ")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("line 2");
  }

  @Test
  void bundledListCanBeRead() {
    assertThat(new BundledThirdPartyComponentRepository().findAll().size()).isGreaterThan(0);
  }

  private static InputStream csv(String... lines) {
    return new ByteArrayInputStream(String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
  }
}
