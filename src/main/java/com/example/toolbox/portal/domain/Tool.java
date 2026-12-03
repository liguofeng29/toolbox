package com.example.toolbox.portal.domain;

import java.util.Objects;

/** ホーム画面に並べるツール。 */
public record Tool(String name, String description, String path) {

  public Tool {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(description, "description");
    if (!path.startsWith("/tools/")) {
      throw new IllegalArgumentException("path must start with /tools/: " + path);
    }
  }
}
