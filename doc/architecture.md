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

### 方針
- Spring Boot のプロジェクトは 1 つだけ。画面のためのビルドの工程（npm など）は持たない。
- JavaScript は、必要になるまで使わない。
- 使うときも、ブラウザの機能を呼ぶ短い処理だけにして、`onclick` 属性に書く。
  - 例: `window.print()`、`<dialog>` の `showModal()`、クリップボードへのコピーと「コピーしました」の表示

**例外**: ブラウザの中で動き続ける画面（今はタイマーだけ）は、処理を `static/js/<tool>.js` に置く（2026-12-03。doc/features/timer/spec.md）。
- 属性に書くと、長くて読めないため。
- テンプレートの最後で読み込む。ビルドの工程やライブラリは使わず、そのままの JavaScript で書く。
- JavaScript が出す文言は、テンプレートから `data-*` 属性で渡す。表示している言語に合わせるため。

### CSS の方針（Pico CSS）
- ボタン・入力欄・表・ヘッダー・カードなどの共通の見た目は、**Pico CSS に任せる。自分では書かない。**
  - ふつうの HTML の要素（`<button>`・`<article>`・`<nav>`・`role="group"` など）を使えば、Pico が見た目を整える。
- `app.css` には、Pico に部品がない**画面ごとの見た目だけ**を書く。
  - 例: カレンダーのマス目、祝日の色分け、印刷のレイアウト
  - 色や余白は、Pico の CSS 変数（`--pico-*`）を使ってそろえる。
- 色は明るい配色だけにする（`<html data-theme="light">`）。暗い配色（ダークテーマ）には対応しない（2026-12-03 PO 決定）。

## パッケージ構成
ツールごとにパッケージを分ける。その中を、DDD のレイヤー（役割ごとの層）に分ける。細かいルールは `.claude/rules/java-coding.md` にある。

```
com.example.toolbox
├── ToolboxApplication
├── shared/                 いくつかの機能で使うもの（Clock の Bean など）
├── portal/                 ホーム画面・ツール一覧
│   ├── domain/             Tool, ToolCatalog
│   └── presentation/       HomeController
└── <feature>/              各ツール（例: calendar）
    ├── domain/             業務ルール。リポジトリのインターフェースもここに置く
    ├── application/        ユースケース（domain を組み合わせて使う）
    ├── infrastructure/     外とのやり取り（ファイル・HTTP など）。domain のインターフェースを実装する
    └── presentation/       Controller
```

依存の向き: `presentation → application → domain ← infrastructure`。domain は、外の技術（ファイルやライブラリ）のことを知らない（依存性逆転）。

## URL の決まり
| パス | 内容 |
|------|------|
| `/` | ホーム（ツール一覧） |
| `/tools/<tool-slug>` | 各ツールの画面 |
| `/licenses` | サードパーティのライセンス |
| `/actuator/health` | ヘルスチェック（アプリが動いているかの確認） |

## 非機能要件（全画面共通）
### レスポンシブ対応【必須】（2026-12-03 PO 決定）
すべての画面は、次の幅で崩れずに使えること。新しい画面の設計書には、必ずレスポンシブの受け入れ条件を入れる。

| 区分 | 幅の目安 | 条件 |
|------|----------|------|
| スマホ | 400px | 横スクロールが出ない。要素は 1 列に並ぶ。ボタンは押せる大きさ（高さ 36px 以上） |
| タブレット | 600〜899px | 横スクロールが出ない |
| PC | 900px 以上 | 設計書のレイアウトどおりに表示される |

- 作り方: 幅は固定の値にしない。`%`・`fr`・`minmax(0, 1fr)` などで指定する。
- レイアウトを切り替える幅（ブレークポイント）は、600px / 900px / 1150px を基本にする。
- 確かめ方: ブラウザの開発者ツールで、400px・768px・1280px の表示を見る。
  - ヘッドレス Chrome は 500px より狭くできないので、400px は人が確かめる。

## 画面の共通部分
仕様と受け入れ条件は [features/portal/spec.md](features/portal/spec.md) にある。
- 共通の `<head>`・ヘッダー・フッターは、`templates/fragments/layout.html` に部品（フラグメント）として置く。各画面は `th:replace` で取り込む。
- 印刷するときは、ヘッダー・フッター・操作ボタンを出さない（`@media print`）。

### ツールの共通部品
入力欄と結果欄があるツール（JSON 整形・YAML ⇔ JSON 変換など）は、次の部品を使う。作り直さない。どのツールも同じ見た目・動きにするため。

| 部品 | 場所 | 内容 |
|------|------|------|
| 誤りの場所 | `shared.ErrorPosition` | 行・列・その行の抜粋と、位置を指す `^` の行 |
| コピーのアイコン | `templates/fragments/copy-button.html` | 結果欄の右上のアイコンと「コピーしました」の表示。`copy('結果欄の id')` で取り込む |
| CSS | `app.css`「入力欄と結果欄のあるツールの共通部品」 | `io-panes`（PC は左右・狭い幅は縦）、`result-box`、`tool-actions`、`error-text`、`error-excerpt` |
| 文言 | `messages*.properties` の `common.*`・`error.location` | 「コピー」「コピーしました」「〇 行目 〇 文字目」 |

## 国際化の方針
画面の文言を、日本語と英語で出す（2026-12-03 PO 決定）。

- 対象の画面: JSON 整形、YAML ⇔ JSON 変換、正規表現テスター、QR コード生成、タイマー、Markdown の変換。
- 対象でない画面: ホーム、年間カレンダー、サードパーティのライセンス、共通のヘッダー・フッター。日本語をテンプレートに直接書く。

決まりごと:
- 文言は、言語ごとのファイルに置く（Spring の `MessageSource`）。
  - `src/main/resources/messages.properties`（日本語。ほかの言語のときもこれを使う）
  - `src/main/resources/messages_en.properties`（英語）
  - キーは `<ツール>.<項目>` の形にする（例: `json.title`）。
- テンプレートでは `#{キー}` で文言を使う。`<html lang>` も、表示している言語にする。
- 言語は、ブラウザの言語設定（`Accept-Language`）だけで決める。英語なら英語、それ以外は日本語（`AcceptHeaderLocaleResolver`）。
- domain は、画面に出す文言を持たない。メッセージは種類（enum）で返し、presentation で言語に合わせた文言に変える。

## ログの方針
ログは Spring Boot の標準の Logback で出す（2026-12-03 PO 決定）。Log4j2 は使わない。
- 理由: 追加の設定が要らない。この規模では、Log4j2 の速さの利点が生きない。
- コードは SLF4J で書くので、あとから Log4j2 に替えることもできる。

決まりごと:
- SLF4J の API（`org.slf4j.Logger`）で書く。Logback だけの API は使わない（あとから替えられるようにするため）。
- 出力先はコンソールだけ（Spring Boot の標準の形）。ファイルへの出力は、必要になったら足す。
- レベルの使い分け:
  | レベル | 使う場面 |
  |--------|----------|
  | ERROR | 処理を続けられない異常。スタックトレースを付ける |
  | WARN | 異常だが、別の方法で処理を続けられる（例: 入力が正しくないので、既定の値で続ける） |
  | INFO | 起動したときの準備の結果、外とのやり取りの結果（件数など） |
  | DEBUG | 開発中の調査用 |
- 外とのやり取り（HTTP・ファイル）は、成功しても失敗しても、結果を 1 行ログに出す。
- 個人情報や秘密の情報は、ログに出さない。

## ツールを追加する手順
1. `doc/features/<tool>/spec.md` を書いて、PO の承認をもらう（`doc/features/_template/` をコピーして使う）。
2. `com.example.toolbox.<tool>` パッケージに、domain / application / presentation を作る（必要なら infrastructure も）。
3. `portal.domain.ToolCatalog` に、ツールをカテゴリ（`ToolCategory`）付きで登録する。ホーム画面の、そのカテゴリの見出しの下にカードが出る。
4. テンプレートを `templates/tools/<tool>.html` に置く。
