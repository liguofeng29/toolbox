package com.example.toolbox.markdownexport.infrastructure;

import org.commonmark.node.Code;
import org.commonmark.node.HardLineBreak;
import org.commonmark.node.Node;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;

/** Markdown の要素から、書式を除いた文字だけを取り出す（見出しをタイトルに、画像を代替テキストにするため）。 */
final class PlainText {

  private PlainText() {}

  static String of(Node node) {
    StringBuilder text = new StringBuilder();
    appendTo(text, node);
    return text.toString();
  }

  private static void appendTo(StringBuilder text, Node node) {
    switch (node) {
      case Text t -> text.append(t.getLiteral());
      case Code c -> text.append(c.getLiteral());
      case SoftLineBreak b -> text.append(' ');
      case HardLineBreak b -> text.append(' ');
      default -> {
        for (Node child = node.getFirstChild(); child != null; child = child.getNext()) {
          appendTo(text, child);
        }
      }
    }
  }
}
