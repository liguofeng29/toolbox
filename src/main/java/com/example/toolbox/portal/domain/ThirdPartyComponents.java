package com.example.toolbox.portal.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** このサービスが使っている、サードパーティのソフトウェアの一覧。 */
public final class ThirdPartyComponents {

  private final List<ThirdPartyComponent> components;

  public ThirdPartyComponents(List<ThirdPartyComponent> components) {
    this.components = List.copyOf(components);
  }

  /** その種類のソフトウェア。名前のアルファベット順（大文字・小文字は区別しない）。 */
  public List<ThirdPartyComponent> of(ComponentKind kind) {
    return components.stream()
        .filter(component -> component.kind() == kind)
        .sorted(Comparator.comparing(ThirdPartyComponent::name, String.CASE_INSENSITIVE_ORDER))
        .toList();
  }

  /** 一覧に書いてある、すべての jar（{@code グループ:成果物}）。 */
  public Set<String> artifacts() {
    Set<String> artifacts = new TreeSet<>();
    components.forEach(component -> artifacts.addAll(component.artifacts()));
    return artifacts;
  }

  public int size() {
    return components.size();
  }
}
