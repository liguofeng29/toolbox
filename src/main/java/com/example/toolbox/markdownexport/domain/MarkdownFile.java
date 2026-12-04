package com.example.toolbox.markdownexport.domain;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/** 画面で選んだ Markdown のファイル。中身を UTF-8 として読み、{@link MarkdownSource} にする。 */
public final class MarkdownFile {

  /**
   * ファイルの大きさの上限（1 MB）。100,000 文字は UTF-8 で最大 400 KB 程度なので、これを超えるファイルは必ず文字数の上限も超える。
   * 巨大なファイルを文字に変換しないための安全策。
   */
  public static final int MAX_BYTES = 1024 * 1024;

  private static final char BYTE_ORDER_MARK = '﻿';

  private final String fileName;
  private final byte[] content;

  public MarkdownFile(String fileName, byte[] content) {
    this.fileName = Objects.requireNonNull(fileName, "fileName");
    this.content = Objects.requireNonNull(content, "content").clone();
  }

  /** 読めないファイルなら、その不備。読めるファイルなら空（文字数などは {@link MarkdownSource#problem()} で確かめる）。 */
  public Optional<InputProblem> problem() {
    if (content.length > MAX_BYTES) {
      return Optional.of(InputProblem.TOO_LONG);
    }
    if (decode().isEmpty()) {
      return Optional.of(InputProblem.NOT_UTF8);
    }
    return Optional.empty();
  }

  /**
   * ファイルの中身を、出力する Markdown にする。文書の名前は、ファイル名から拡張子を除いたもの（{@code memo.md} → {@code memo}）。
   *
   * @throws IllegalStateException 読めないファイルのとき（先に {@link #problem()} で確かめること）
   */
  public MarkdownSource toSource() {
    String markdown =
        decode().orElseThrow(() -> new IllegalStateException("file is not readable as UTF-8"));
    return new MarkdownSource(documentName(), markdown);
  }

  /** UTF-8 として読めなければ空。先頭の BOM は除く（Windows のメモ帳などが付けるため）。 */
  private Optional<String> decode() {
    if (content.length > MAX_BYTES) {
      return Optional.empty();
    }
    try {
      String text =
          StandardCharsets.UTF_8
              .newDecoder()
              .onMalformedInput(CodingErrorAction.REPORT)
              .onUnmappableCharacter(CodingErrorAction.REPORT)
              .decode(ByteBuffer.wrap(content))
              .toString();
      return Optional.of(stripByteOrderMark(text));
    } catch (CharacterCodingException e) {
      return Optional.empty();
    }
  }

  private static String stripByteOrderMark(String text) {
    return !text.isEmpty() && text.charAt(0) == BYTE_ORDER_MARK ? text.substring(1) : text;
  }

  /** ブラウザによってはフォルダを含めて送ってくるので、最後の区切り文字より後ろだけを使う。 */
  private String documentName() {
    String baseName =
        fileName.substring(Math.max(fileName.lastIndexOf('/'), fileName.lastIndexOf('\\')) + 1);
    int extensionStart = baseName.lastIndexOf('.');
    String withoutExtension = extensionStart > 0 ? baseName.substring(0, extensionStart) : baseName;
    return withoutExtension.isBlank() ? MarkdownSource.PASTED_DOCUMENT_NAME : withoutExtension;
  }
}
