package com.example.toolbox.markdownexport.domain;

/** 出力の結果。ファイルを作れた・入力の不備のどちらか。 */
public sealed interface ExportResult {

  /** ファイルを作れた。 */
  record Exported(ExportedFile file) implements ExportResult {}

  /** 入力に不備があるため、ファイルを作らなかった。 */
  record Rejected(InputProblem problem) implements ExportResult {}
}
