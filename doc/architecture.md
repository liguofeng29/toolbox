# 全体設計

## 技術スタック
| 項目 | 採用技術 |
|------|----------|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 4.2（Spring MVC） |
| 画面 | Thymeleaf（サーバーサイドレンダリング） |
| CSS | Pico CSS 2（WebJars で導入）＋ 画面固有の最小限の CSS（`static/css/app.css`） |
| ロギング | SLF4J + Logback（Spring Boot 標準） |
| ビルド | Gradle（wrapper 同梱） |
| 整形 | Spotless + google-java-format |
| テスト | JUnit 5 / AssertJ / MockMvc |
| 実行環境 | Google Cloud Run（コンテナ。詳細は [deployment.md](deployment.md)） |

方針: 単一の Spring Boot プロジェクトで、フロントエンドのビルド工程を持たない。JavaScript は必要になるまで使わない。使う場合も、ブラウザ標準の機能を呼ぶ短い処理（例: `window.print()`、`<dialog>` の `showModal()`、クリップボードへのコピーと「コピーしました」の表示）にとどめ、`onclick` 属性に書く。

例外: ブラウザの中で状態を持って動き続ける画面（今はタイマーだけ）は、処理を `static/js/<tool>.js` に 1 ファイルで置き、テンプレートの最後で読み込む。属性に書くと長くて読めないため（2026-12-03。doc/features/timer/spec.md）。ビルド工程やライブラリは使わず、素の JavaScript で書く。JavaScript が出す文言は、テンプレートから `data-*` 属性で渡して言語に合わせる。

### CSS の方針（Pico CSS）
- ボタン・入力欄・表・ヘッダー・カードなどの共通の見た目は **Pico CSS に任せ、自前で書かない**。素の HTML 要素（`<button>`・`<article>`・`<nav>`・`role="group"` など）を使えば Pico が整える。
- `app.css` には、Pico に部品がない**画面固有の見た目だけ**を書く（例: カレンダーのグリッド、祝日の色分け、印刷レイアウト）。書くときは Pico の CSS 変数（`--pico-*`）を使って色や余白をそろえる。
- 配色はライトテーマに固定する（`<html data-theme="light">`）。ダークテーマには対応しない（2026-12-03 PO 決定）。

## パッケージ構成
ツール（機能）ごとにパッケージを分け、その中を DDD のレイヤーに分ける（詳細なルールは `.claude/rules/java-coding.md`）。

```
com.example.toolbox
├── ToolboxApplication
├── shared/                 機能をまたいで使うもの（Clock の Bean 定義など）
├── portal/                 ホーム画面・ツール一覧
│   ├── domain/             Tool, ToolCatalog
│   └── presentation/       HomeController
└── <feature>/              各ツール（例: calendar）
    ├── domain/             業務ルール。リポジトリのインターフェースもここに置く
    ├── application/        ユースケース
    ├── infrastructure/     外部とのやり取り（ファイル・HTTP など）。domain のインターフェースを実装する
    └── presentation/       Controller
```

依存の向き: `presentation → application → domain ← infrastructure`（依存性逆転。domain は外部の技術を知らない）。

## URL 規約
| パス | 内容 |
|------|------|
| `/` | ホーム（ツール一覧） |
| `/tools/<tool-slug>` | 各ツールの画面 |
| `/actuator/health` | ヘルスチェック |

## 非機能要件（全画面共通）
### レスポンシブ対応【必須】（2026-12-03 PO 決定）
全ての画面は、次の幅で崩れずに使えること。新しい画面の設計書には、必ずレスポンシブの受け入れ条件を入れる。

| 区分 | 幅の目安 | 条件 |
|------|----------|------|
| スマホ | 400px | 横スクロールが出ない。要素は 1 列に並ぶ。ボタンは押せる大きさ（高さ 36px 以上） |
| タブレット | 600〜899px | 横スクロールが出ない |
| PC | 900px 以上 | 設計書のレイアウトどおりに表示される |

- 実装の決まりごと: 幅は固定値ではなく `%`・`fr`・`minmax(0, 1fr)` などで指定する。ブレークポイントは 600px / 900px / 1150px を基本にする。
- 確認方法: 開発者ツールのデバイス表示で 400px・768px・1280px を確認する（ヘッドレス Chrome は 500px 未満にできないため、400px は手動で確認する）。

## 画面の共通部分
仕様と受け入れ条件は [features/portal/spec.md](features/portal/spec.md) を参照。
- `templates/fragments/layout.html` に共通の `<head>`・ヘッダー・フッターをフラグメントとして定義し、各画面は `th:replace` で取り込む。
- 印刷時はヘッダー・フッター・操作ボタンを表示しない（`@media print`）。

### ツールの共通部品
入力欄と結果欄を持つツール（JSON 整形・YAML ⇔ JSON 変換など）は、次の部品を使う。新しいツールでも同じ見た目・動きにするため、作り直さない。

| 部品 | 場所 | 内容 |
|------|------|------|
| 誤りの場所 | `shared.ErrorPosition` | 行・列・その行の抜粋と、位置を指す `^` の行 |
| コピーのアイコン | `templates/fragments/copy-button.html` | 結果欄の右上のアイコンと「コピーしました」の表示。`copy('結果欄の id')` で取り込む |
| CSS | `app.css`「入力欄と結果欄のあるツールの共通部品」 | `io-panes`（PC は左右・狭い幅は縦）、`result-box`、`tool-actions`、`error-text`、`error-excerpt` |
| 文言 | `messages*.properties` の `common.*`・`error.location` | 「コピー」「コピーしました」「〇 行目 〇 文字目」 |

## 国際化の方針
（2026-12-03 PO 決定。今は JSON 整形の画面だけが対象。doc/features/json-formatter/spec.md）

- 文言は Spring の `MessageSource` で、言語ごとのファイルに置く: `src/main/resources/messages.properties`（日本語・既定）、`messages_en.properties`（英語）。キーは `<ツール>.<項目>`（例: `json.title`）。
- テンプレートでは `#{キー}` で参照する。`<html lang>` も表示している言語にする。
- 言語はブラウザの言語設定（`Accept-Language`）だけで決める（`AcceptHeaderLocaleResolver`。対応する言語は `ja`・`en`、既定は `ja`）。
- domain は表示用の文言を持たない。メッセージは種類（enum）で返し、presentation で言語に合わせた文言に変える。
- 国際化していない画面は、今までどおり日本語をテンプレートに直接書いてよい。

## ロギング方針
（2026-12-03 PO 決定: ロギング実装は Log4j2 ではなく Spring Boot 標準の Logback を使う。理由: 追加設定が不要で、この規模では Log4j2 の性能面の利点が効かない。SLF4J で書くため、後から差し替えられる）

- SLF4J の API（`org.slf4j.Logger`）で書く。Logback 固有の API は使わない（実装を差し替えられるようにするため）。
- 出力先はコンソールだけ（Spring Boot の標準書式）。ファイル出力は必要になったら追加する。
- レベルの使い分け:
  | レベル | 使う場面 |
  |--------|----------|
  | ERROR | 処理を続けられない異常。スタックトレースを付ける |
  | WARN | 異常だが、代わりの手段で処理を続けられる（例: 任意の入力が不正なので既定値で続ける） |
  | INFO | 起動時の初期化結果、外部とのやり取りの結果（件数など） |
  | DEBUG | 開発時の調査用 |
- 外部とのやり取り（HTTP・ファイル）は、成功・失敗のどちらでも結果を 1 行ログに出す。
- 個人情報や秘密情報はログに出さない。

## ツールを追加する手順
1. `doc/features/<tool>/spec.md` を書いて PO の承認を得る（`doc/features/_template/` をコピーして使う）。
2. `com.example.toolbox.<tool>` パッケージに domain / application / presentation（必要なら infrastructure）を実装する。
3. `portal.domain.ToolCatalog` にツールを、カテゴリ（`ToolCategory`）を付けて登録する（ホーム画面の、そのカテゴリの見出しの下にカードが表示される）。
4. テンプレートを `templates/tools/<tool>.html` に置く。
