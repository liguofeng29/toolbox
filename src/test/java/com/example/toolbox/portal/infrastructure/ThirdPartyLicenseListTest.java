package com.example.toolbox.portal.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

import com.example.toolbox.portal.domain.ThirdPartyComponents;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * サードパーティのライセンスの一覧（third-party-licenses.csv）が、アプリが実際に使う jar と合っていること（doc/features/portal/spec.md
 * v1.3 AC-P16）。
 *
 * <p>実際に使う jar の一覧は、Gradle がシステムプロパティ {@code toolbox.runtimeArtifacts} で渡す（build.gradle）。
 */
class ThirdPartyLicenseListTest {

  private final ThirdPartyComponents components =
      new BundledThirdPartyComponentRepository().findAll();

  @Test
  void acP16_everyRuntimeJarIsListed() {
    Set<String> notListed = new TreeSet<>(runtimeArtifacts());
    notListed.removeAll(components.artifacts());

    assertThat(notListed).as("third-party-licenses.csv に、ライブラリのライセンスを追加してください").isEmpty();
  }

  @Test
  void acP16_noUnusedLibraryIsListed() {
    Set<String> unused = new TreeSet<>(components.artifacts());
    unused.removeAll(runtimeArtifacts());

    assertThat(unused).as("使わなくなったライブラリを third-party-licenses.csv から消してください").isEmpty();
  }

  /** IDE から直接実行したときはプロパティがないので、確かめずに飛ばす（Gradle で実行すれば必ず確かめる）。 */
  private static Set<String> runtimeArtifacts() {
    String property = System.getProperty("toolbox.runtimeArtifacts");
    assumeThat(property).as("run with Gradle").isNotBlank();
    return Arrays.stream(property.split(",")).collect(Collectors.toSet());
  }
}
