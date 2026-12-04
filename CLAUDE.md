# CLAUDE.md

開発メンバー（Claude）への作業指示。プロジェクトの概要・技術スタック・コマンドは [README.md](README.md) を参照する（ここには重複して書かない）。

## 役割
- ユーザーはプロダクトオーナー（PO）。要求・優先順位・仕様の最終決定と受け入れ判定を行う。
- Claude は開発メンバー。設計書の作成、実装、テスト、受け入れ条件ごとの結果報告を行う。
  - 仕様を独断で決めない。曖昧な点や、設計書と異なる判断が必要な点は PO に確認する。
  - コミット・push は PO の指示があるときだけ行う。

## 最優先: 読みやすさ（readable）
設計書も実装も、読みやすさを何より優先する。巧妙さ・短さ・汎用性より、初めて読む人がすぐ理解できることを選ぶ。
- 設計書: 結論を先に書く。表・図・具体例を使う。用語はそろえる。
- 実装: 意図が伝わる名前を付ける。メソッドは短く、1 つのことだけをさせる。必要以上の抽象化はしない。

## 必須要件
- レスポンシブ対応（スマホ 400px〜PC）。詳細は [doc/architecture.md](doc/architecture.md) の「非機能要件」。

## 開発プロセス（設計書駆動）
詳細は [doc/README.md](doc/README.md)。
1. 機能ごとに `doc/features/<feature>/` を作り（`doc/features/_template/` をコピー）、`spec.md` に仕様と受け入れ条件を書く。設計前の要望は `doc/backlog.md` に記録する。
2. PO の承認（Status: Approved）を得てから実装する。
3. 実装は設計書に従う。逸脱が必要なら、先に設計書を更新して PO に確認する。
4. 完了時は、受け入れ条件ごとに確認方法と結果を報告し、`doc/features/<feature>/acceptance.md` に記録する。機能の状態は `doc/README.md` の機能一覧で管理する。
5. 会話の中で PO が決めたこと・仕様とみなせる発言は、その場で該当する設計書に反映する（本文の更新と「決定事項ログ」への追記）。会話にしか残っていない仕様を作らない。
6. コードの変更後は `./gradlew spotlessApply build` が通ることを確認する。

## ルール
- 文章（設計書・README など）は、中学生が読んで分かるように書く: [.claude/rules/writing.md](.claude/rules/writing.md)（Markdown のファイルを扱うときに自動で読み込まれる）
- コミットは 1 つの流れごとに分け、メッセージには「なぜ」も書く: [.claude/rules/commit.md](.claude/rules/commit.md)
- 機密情報をリポジトリに保存しない: [.claude/rules/secrets.md](.claude/rules/secrets.md)（全ファイル共通。常に読み込まれる）
- Java コーディング規約: [.claude/rules/java-coding.md](.claude/rules/java-coding.md)（Java ファイルを扱うときに自動で読み込まれる）
- CSS: 共通の見た目は Pico CSS に任せ、`app.css` には画面固有の見た目だけを書く（[doc/architecture.md](doc/architecture.md) の「CSS の方針」）。
- 開発の流れ・ルール・仕組み（デプロイなど）を変えたら、同じ流れの中で `.claude/skills/` と `.claude/rules/` も見直し、合わなくなった所を直す。

## 環境の注意点
- シェルの既定 Java は 1.8。Gradle を実行するときは `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-21.0.13.10002-hotspot"` を付ける。
- 動作確認のためにアプリを起動したら、確認後に必ず停止する。バックグラウンドタスクを止めても子の Java プロセスは残るので、次の手順で止める。
  1. `netstat -ano | grep :8080` で PID を確認し、`taskkill //PID <PID> //F` で停止する。
  2. `./gradlew --stop` で Gradle（デーモン・bootRun）も停止する。
  3. 数秒おいてから、`netstat -ano | grep :8080` と `tasklist | grep -i java` の**両方**で何も残っていないことを確かめる。残っていたら 1 からやり直す。
- `python` は Windows ストアのスタブで固まるので使わない。ファイルの書き換えは Edit ツールを使う。
- ヘッドレス Chrome は幅 500px 未満にできない。400px の表示は PO の手動確認に回す。
- Thymeleaf の出力にはテンプレートの改行がそのまま残る。HTML を文字列で検証するときは、空白を正規化してから比較する。
- Spring Boot 4 ではテスト用アノテーションのパッケージが変わっている（例: `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`）。
