# toolbox

[![build](https://github.com/liguofeng29/toolbox/actions/workflows/build.yml/badge.svg)](https://github.com/liguofeng29/toolbox/actions/workflows/build.yml)

便利な Web ツールを、少しずつ足していく Web サービスです。

**公開中のサービス: https://toolbox-kdkk6qeq4q-an.a.run.app**（しばらく使われていないと、最初の表示に数秒かかります）

**AI 駆動開発の学習**が目的です。PO（人間）と開発メンバー（Claude）の 2 人で、設計書を先に書いてから作っています。

## 技術スタック
| 項目 | 使っているもの |
|------|----------------|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 4.2（Spring MVC） |
| 画面 | Thymeleaf（サーバーで HTML を作る）＋ Pico CSS |
| ビルド | Gradle（wrapper 同梱） |
| テスト | JUnit 5 / AssertJ / MockMvc |
| 実行環境 | Google Cloud Run（[doc/deployment.md](doc/deployment.md)） |

## 全体の仕組み
```
ブラウザ ──▶ Cloud Run（Spring Boot のアプリ 1 つ）──▶ HTML を返す
                ▲
GitHub に push ─┘ GitHub Actions がテストして、自動で反映する
```
- 1 つの Spring Boot のアプリが、すべてのツールの画面を返します。データベースはありません。
- ツールごとにパッケージを分けています。詳しくは [doc/architecture.md](doc/architecture.md) にあります。
- master に push すると、テストに合格したときだけ Cloud Run に反映されます。詳しくは [doc/deployment.md](doc/deployment.md) にあります。

## 使い方（開発）
前提: JDK 21（環境変数 `JAVA_HOME` を JDK 21 に向ける）

```sh
./gradlew bootRun         # 起動 → http://localhost:8080（止めるときは Ctrl+C）
./gradlew build           # コンパイル + テスト + 整形チェック
./gradlew spotlessApply   # Google Java Style に自動で整形する（コミットの前に実行）
```

GitHub に push すると、GitHub Actions が動きます。
- どのブランチでも: `./gradlew build`（[.github/workflows/build.yml](.github/workflows/build.yml)）
- master だけ: テストのあと Cloud Run に反映（[.github/workflows/deploy.yml](.github/workflows/deploy.yml)）

## ドキュメント
| ファイル | 内容 | 読む人 |
|----------|------|--------|
| [doc/README.md](doc/README.md) | 開発の体制と進め方。機能の一覧と状態 | 開発に関わる人 |
| [doc/architecture.md](doc/architecture.md) | 全体の設計（パッケージ構成・非機能要件・CSS とログの方針） | 開発に関わる人 |
| [doc/deployment.md](doc/deployment.md) | デプロイ（料金・構成・初回の準備・セキュリティ） | デプロイする人 |
| [doc/features/](doc/features/) | 機能ごとの仕様（`spec.md`）と受け入れの確認結果（`acceptance.md`） | 開発に関わる人 |
| [doc/backlog.md](doc/backlog.md) | まだ設計していない要望・アイデア | PO |
| [CLAUDE.md](CLAUDE.md) | 開発メンバー（Claude）への作業の指示 | Claude（人は読まなくてよい） |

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
| JSON 整形 | `/tools/json-formatter` | JSON の整形・圧縮と、書き方の誤りの場所の表示 |
| YAML ⇔ JSON 変換 | `/tools/yaml-json` | YAML と JSON の相互変換と、書き方の誤りの場所の表示 |
| 正規表現テスター | `/tools/regex-tester` | 正規表現の一致した部分とグループの表示 |
