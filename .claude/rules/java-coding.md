---
paths:
  - "**/*.java"
---

# Java コーディング規約

## 0. 最優先: 読みやすさ
以下の規約どうしがぶつかったら、**読みやすい方**を選ぶ（例: DRY のために無理に共通化して読みにくくなるなら、重複を残す）。
- 名前で意図を伝える。コメントは「なぜ」だけを書く。
- メソッドは上から下へ読める順に並べる（公開メソッド → それが呼ぶ private メソッド）。
- 使わない拡張ポイントや汎用化は作らない（YAGNI）。

## 1. スタイル: Google Java Style Guide に準拠
- 整形は人手でやらず `./gradlew spotlessApply`（google-java-format）に任せる。`./gradlew build` の spotlessCheck が通ること。
- 命名: クラスは `UpperCamelCase`、メソッド・変数は `lowerCamelCase`、定数は `UPPER_SNAKE_CASE`、パッケージはすべて小文字。
- ワイルドカード import は使わない。static import はテストのアサーションなどに限る。
- `@Override` は必ず付ける。catch した例外を握りつぶさない。
- Javadoc は公開 API と「なぜそうするか」が自明でない箇所に書く。コードを言い換えるだけのコメントは書かない。

## 2. DDD（ドメイン駆動設計）
機能ごとのパッケージの中を、次のレイヤーに分ける。

```
com.example.toolbox.<feature>
├── domain/         エンティティ・値オブジェクト・ドメインサービス（業務ルールはここに置く）
├── application/    ユースケース（ドメインを組み合わせる。業務ルールは書かない）
├── infrastructure/ 外部とのやり取り（ファイル・HTTP など）。domain のインターフェースを実装する
└── presentation/   Controller・画面用モデル（入出力の変換だけを行う）
```

- **依存の向き**: `presentation → application → domain ← infrastructure`。domain は他のレイヤーにも Spring にも依存しない（`@Component` も付けない）。Bean の登録は application 層か設定クラスで行う。
- **リポジトリ**: データの取得元は、domain にインターフェースを置き、infrastructure で実装する（依存性逆転）。
- **値オブジェクト**: `record` か不変クラスで作り、生成時に不変条件を検証する（不正な値のインスタンスを作れないようにする）。プリミティブ型をそのまま持ち回らない（例: `int year` ではなく `CalendarYear`）。
- **ファーストクラスコレクション**: `List<X>` を外に出す代わりに、振る舞いを持つコレクション型で包む。
- **ユビキタス言語**: 設計書で使っている用語をクラス名・メソッド名に使う。日本固有の概念（祝日名など）は、日本語の値をそのまま持ってよい。
- 現在時刻は `java.time.Clock` を注入して取得する（`LocalDate.now()` を直接呼ばない）。

## 3. 設計原則
- **SOLID**
  - S: 1 クラス 1 責務。「〜と〜をする」と説明が要るクラスは分割する。
  - O: 種類が増える箇所（例: 祝日の種類）はインターフェース＋実装で拡張し、既存コードの if/switch を増やさない。
  - L: サブタイプはスーパータイプの契約を破らない。
  - I: 利用側が必要とするメソッドだけを持つ小さなインターフェースにする。
  - D: 具象ではなく抽象に依存する。依存はコンストラクタで注入する（フィールドインジェクションは使わない）。
- **DRY**: 同じ知識（ルール・定数・変換）を 2 か所に書かない。ただし、偶然見た目が似ているだけのコードは無理に共通化しない。
- **Tell, Don't Ask**: オブジェクトの状態を取り出して外で判断せず、判断をそのオブジェクトのメソッドにさせる。
  - ✗ `if (day.getDate().getDayOfWeek() == SUNDAY || holidays.contains(day.getDate()))`
  - ✓ `day.isRestDay()`
- getter / setter を機械的に作らない。setter は原則として作らない（不変を基本とする）。
- `null` を返さない。値がないことは `Optional` で表す。引数の `null` は早めに弾く。

## 4. ロギング
- `private static final Logger log = LoggerFactory.getLogger(Xxx.class);`（SLF4J）。Logback 固有の API は使わない。
- メッセージはプレースホルダーで書く: `log.info("loaded {} holidays", count)`（文字列連結はしない）。
- レベルの使い分けは `doc/architecture.md` の「ロギング方針」に従う。例外は最後の引数に渡してスタックトレースを残す。
- domain ではログを出さない（ログは infrastructure と application の責務）。

## 5. テスト
- ドメインのテストは Spring なしの JUnit 5 + AssertJ で書く。
- Controller は `@WebMvcTest` で、画面の表示内容（model・HTML）を検証する。
- テストメソッド名から、どの受け入れ条件・振る舞いを確かめるのかが分かるようにする（例: `ac04_previousYearDisabledAtMinYear`）。
