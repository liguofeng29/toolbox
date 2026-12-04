# toolbox

[![build](https://github.com/liguofeng29/toolbox/actions/workflows/build.yml/badge.svg)](https://github.com/liguofeng29/toolbox/actions/workflows/build.yml)

便利な Web ツールを少しずつ追加していく Web サービスです。
**AI 駆動開発の学習**を目的に、PO（人間）と開発メンバー（Claude）の体制で、設計書駆動で開発しています。

**公開中のサービス: https://toolbox-kdkk6qeq4q-an.a.run.app**（Google Cloud Run。しばらく使われていないと、最初の表示に数秒かかります）

## 提供しているツール
ホーム画面と同じカテゴリ・順番で並べています（ツールがまだないカテゴリは載せていません）。

### 日付・暦
| ツール | URL | 概要 |
|--------|-----|------|
| 年間カレンダー | `/tools/year-calendar` | 1 年分のカレンダーを祝日付きで表示・印刷 |
| タイマー | `/tools/timer` | カウントダウンのタイマーと、ラップ付きのストップウォッチ |

### 文章
| ツール | URL | 概要 |
|--------|-----|------|
| Markdown の変換 | `/tools/markdown-export` | Markdown を HTML・PDF に変換してダウンロード |

### 画像
| ツール | URL | 概要 |
|--------|-----|------|
| QR コード生成 | `/tools/qr-code` | URL や文章から QR コードを作り、PNG で保存 |

### 開発者向け
| ツール | URL | 概要 |
|--------|-----|------|
| JSON 整形 | `/tools/json-formatter` | JSON の整形・圧縮と、文法の誤りの場所の表示 |
| YAML ⇔ JSON 変換 | `/tools/yaml-json` | YAML と JSON の相互変換と、書き方の誤りの場所の表示 |
| 正規表現テスター | `/tools/regex-tester` | 正規表現の一致した部分とグループの表示 |

## 技術スタック
| 項目 | 採用技術 |
|------|----------|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 4.2（Spring MVC） |
| 画面 | Thymeleaf（サーバーサイドレンダリング）＋ Pico CSS |
| ビルド | Gradle（wrapper 同梱） |
| テスト | JUnit 5 / AssertJ / MockMvc |
| 実行環境 | Google Cloud Run（[doc/deployment.md](doc/deployment.md)） |

詳しくは [doc/architecture.md](doc/architecture.md) を参照してください。

## 前提
- JDK 21（環境変数 `JAVA_HOME` を JDK 21 に向ける）

## 使い方
```sh
./gradlew bootRun         # 起動 → http://localhost:8080（停止は Ctrl+C）
./gradlew build           # コンパイル + テスト + 整形チェック
./gradlew spotlessApply   # Google Java Style に自動整形（コミット前に実行）
```

GitHub に push すると、GitHub Actions が `./gradlew build` を実行する（[.github/workflows/build.yml](.github/workflows/build.yml)）。

## ドキュメント
| ファイル | 内容 |
|----------|------|
| [doc/README.md](doc/README.md) | 開発体制（PO・開発メンバー）と設計書駆動のフロー |
| [doc/architecture.md](doc/architecture.md) | 全体設計（パッケージ構成・非機能要件・CSS とロギングの方針） |
| [doc/features/](doc/features/) | 機能ごとのフォルダ（仕様 `spec.md` と受け入れ確認結果 `acceptance.md`） |
| [doc/backlog.md](doc/backlog.md) | まだ設計していない要望・アイデア（TODO） |
| [CLAUDE.md](CLAUDE.md) | 開発メンバー（Claude）向けの作業指示。人が読む必要はない |
