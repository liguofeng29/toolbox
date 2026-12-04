# 同梱フォント

Markdown の変換（doc/features/markdown-export/spec.md）で、PDF に埋め込むフォント。

| ファイル | 用途 | 入手元 | ライセンス |
|----------|------|--------|------------|
| `NotoSansJP-Regular.ttf` / `NotoSansJP-Bold.ttf` | 本文・見出し（日本語を含む） | Google Fonts（静的な TrueType 版） | SIL OFL 1.1（`OFL-NotoSansJP.txt`） |
| `NotoSansMono-Regular.ttf` | コード | notofonts（hinted / ttf） | SIL OFL 1.1（`OFL-NotoSansMono.txt`） |

- TrueType（.ttf）の静的なフォントを使う。PDF を作るライブラリ（OpenHTMLtoPDF / PDFBox）は、CFF 形式の .otf を埋め込めず、可変フォントは細字（Thin）として埋め込んでしまうため。
