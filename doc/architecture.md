# 全体設計

## 技術スタック
| 種類 | 使っているもの |
|------|----------------|
| 言語 | Java 21 |
| プロジェクト管理ツール | Gradle |
| Web フレームワーク | Spring Boot 4.2 |
| テンプレートエンジン | Thymeleaf |
| CSS フレームワーク | Pico CSS 2（WebJars で入れる）＋ 画面ごとの少しの CSS（`static/css/app.css`） |
| ログのライブラリ | SLF4J + Logback（Spring Boot の標準） |
| コードの整形ツール | Spotless + google-java-format |
| テストフレームワーク | JUnit 5 / AssertJ / MockMvc |
| 実行環境 | Google Cloud Run（コンテナ。詳しくは [deployment.md](deployment.md)） |

## 方針
- Spring Boot のアプリは 1 つだけ。
- JavaScript は、必要なときだけ使う。
- ブラウザの中で動き続ける画面（今はタイマー）は、処理を `static/js/<tool>.js` に置く。JavaScript が出す文言は、テンプレートから `data-*` 属性で渡す。

## CSS の方針
- 共通の見た目（ボタン・入力欄・表など）は、Pico CSS に任せる。
- `app.css` には、画面ごとの見た目だけを書く。色や余白は、Pico の CSS 変数（`--pico-*`）を使う。
- 配色は明るいものだけ（`<html data-theme="light">`）。

## パッケージ構成
ツールごとにパッケージを分け、その中を役割ごとの層に分ける（細かいルールは `.claude/rules/java-coding.md`）。

```
com.example.toolbox
├── ToolboxApplication
├── shared/                 いくつかの機能で使うもの（Clock の Bean など）
├── portal/                 ホーム画面・ツール一覧・ライセンスのページ
└── <feature>/              各ツール（例: calendar）
    ├── domain/             業務ルール。リポジトリのインターフェースもここに置く
    ├── application/        ユースケース
    ├── infrastructure/     外とのやり取り（ファイル・HTTP など）
    └── presentation/       Controller
```

依存の向き: `presentation → application → domain ← infrastructure`。domain は外の技術を知らない。

## URL の決まり
| パス | 内容 |
|------|------|
| `/` | ホーム（ツール一覧） |
| `/tools/<tool-slug>` | 各ツールの画面 |
| `/licenses` | サードパーティのライセンス |
| `/actuator/health` | ヘルスチェック |

## 非機能要件（全画面共通）
### レスポンシブ対応【必須】
すべての画面は、次の幅で崩れずに使えること。新しい画面の設計書には、レスポンシブの受け入れ条件を必ず入れる。

| 区分 | 幅の目安 | 条件 |
|------|----------|------|
| スマホ | 400px | 横スクロールが出ない。要素は 1 列に並ぶ。ボタンは押せる大きさ（高さ 36px 以上） |
| タブレット | 600〜899px | 横スクロールが出ない |
| PC | 900px 以上 | 設計書のレイアウトどおりに表示される |

- 幅は固定の値にせず、`%`・`fr`・`minmax(0, 1fr)` などで指定する。切り替える幅は 600px / 900px / 1150px。
- 400px・768px・1280px で確かめる。400px は人が確かめる（ヘッドレス Chrome は 500px より狭くできない）。

## 画面の共通部分
仕様は [features/portal/spec.md](features/portal/spec.md)。
- 共通の `<head>`・ヘッダー・フッターは `templates/fragments/layout.html` に置き、各画面は `th:replace` で取り込む。
- 印刷するときは、ヘッダー・フッター・操作ボタンを出さない（`@media print`）。

### ツールの共通部品
入力欄と結果欄があるツールは、次の部品を使う（作り直さない）。

| 部品 | 場所 | 内容 |
|------|------|------|
| 誤りの場所 | `shared.ErrorPosition` | 行・列・その行の抜粋と、位置を指す `^` の行 |
| コピーのアイコン | `templates/fragments/copy-button.html` | 結果欄の右上のアイコンと「コピーしました」の表示。`copy('結果欄の id')` で取り込む |
| CSS | `app.css`「入力欄と結果欄のあるツールの共通部品」 | `io-panes`、`result-box`、`tool-actions`、`error-text`、`error-excerpt` |
| 文言 | `messages*.properties` の `common.*`・`error.location` | 「コピー」「コピーしました」「〇 行目 〇 文字目」 |

## 国際化の方針
- 対象の画面: JSON 整形、YAML ⇔ JSON 変換、正規表現テスター、QR コード生成、タイマー、Markdown の変換。ほかの画面は日本語だけ。
- 文言は `messages.properties`（日本語）と `messages_en.properties`（英語）に置く。キーは `<ツール>.<項目>`。テンプレートでは `#{キー}` で使う。
- 言語はブラウザの言語設定（`Accept-Language`）で決める。英語なら英語、それ以外は日本語。
- domain は文言を持たない。種類（enum）で返し、presentation で文言に変える。

## ログの方針
- SLF4J で書く（実装は Logback）。出力先はコンソールだけ。
- レベルの使い分け:
  | レベル | 使う場面 |
  |--------|----------|
  | ERROR | 処理を続けられない異常。スタックトレースを付ける |
  | WARN | 異常だが、別の方法で処理を続けられる |
  | INFO | 起動したときの準備の結果、外とのやり取りの結果（件数など） |
  | DEBUG | 開発中の調査用 |
- 外とのやり取り（HTTP・ファイル）は、結果を 1 行ログに出す。
- 個人情報や秘密の情報は、ログに出さない。

## ツールを追加する手順
1. `doc/features/<tool>/spec.md` を書いて、PO の承認をもらう（`doc/features/_template/` をコピーする）。
2. `com.example.toolbox.<tool>` パッケージに、domain / application / presentation を作る（必要なら infrastructure も）。
3. `portal.domain.ToolCatalog` に、ツールをカテゴリ付きで登録する。
4. テンプレートを `templates/tools/<tool>.html` に置く。

## 決定事項ログ
上の方針を決めたときの記録。方針の本文には結論だけを書き、理由や経緯はここに残す。

| 日付 | 決定事項 | 決定者 |
|------|----------|--------|
| 2026-12-03 | すべての画面でレスポンシブ対応を必須にする（スマホ 400px〜PC） | PO |
| 2026-12-03 | 配色は明るいもの（ライトテーマ）だけにする。暗い配色（ダークテーマ）には対応しない | PO |
| 2026-12-03 | 国際化は日本語と英語。言語はブラウザの言語設定だけで決め、画面での切り替えは置かない。JSON 整形から始めた（doc/features/json-formatter/spec.md） | PO |
| 2026-12-03 | ログは Spring Boot の標準の Logback で出す。Log4j2 は使わない。理由: 追加の設定が要らない。この規模では Log4j2 の速さの利点が生きない。コードは SLF4J で書くので、あとから替えられる | PO |
| 2026-12-03 | ブラウザの中で動き続ける画面（タイマー）だけは、JavaScript を `static/js/<tool>.js` に置く。属性（`onclick`）に書くと長くて読めないため（doc/features/timer/spec.md） | 開発メンバー（PO が受け入れ時に確認） |
| 2026-12-04 | 実行環境は Google Cloud Run にする（理由と経緯は doc/deployment.md の決定事項ログ） | PO |
| 2026-12-04 | 全体設計には結論だけを書き、理由や経緯はこの決定事項ログに残す | PO |
