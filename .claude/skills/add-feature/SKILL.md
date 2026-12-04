---
name: add-feature
description: 新しい機能（ツール・画面）を、設計書駆動の開発フローに沿って追加する。設計書（Draft）の作成から、PO の承認、実装、受け入れ条件ごとの報告、受け入れ後の Done 化までを段階ごとに進める。既存の機能を直すときは fix-feature を使う。
---

# 新しい機能を追加する

開発フローの正本は [doc/README.md](../../../doc/README.md)。この skill は、その手順を漏れなく進めるためのチェックリスト。食い違ったら doc/README.md に従い、この skill を直す。

## 0. 今どの段階かを決める
`doc/README.md` の機能一覧と `doc/features/<feature>/spec.md` の Status を見て、次の表から始める段階を選ぶ。

| 今の状態 | 始める段階 |
|----------|------------|
| 機能一覧にない（backlog.md の種類が「新規」の要望、または PO の新しい要望） | 1. 設計 |
| Status が Draft | 1. 設計（PO の指摘を反映して、承認を待つ） |
| Status が Approved で、まだ実装していない | 2. 実装 |
| 実装済みで、acceptance.md が未記入 | 3. 報告 |
| PO が「受け入れ OK」と言った | 4. 受け入れ |

## 1. 設計（Draft）
- [ ] 機能のフォルダ名（英小文字・ハイフン区切り。例: `year-calendar`）を決める。迷ったら PO に確認する。
- [ ] `doc/features/_template/` を `doc/features/<feature>/` にコピーする。
- [ ] `spec.md` を書く。Status は `Draft`。文章は `.claude/rules/writing.md` に従う。
  - 受け入れ条件は Given / When / Then で、検証できる形にする。
  - レスポンシブ（400px〜PC）の受け入れ条件を必ず入れる。
  - 決めきれない点は「8. 未決事項」に書き、独断で決めない。
- [ ] `doc/backlog.md` に該当する要望があれば消し、残りの「優先」を振り直す。
- [ ] `doc/README.md` の機能一覧に行を追加する（状態 `WIP`、Status `Draft`）。
- [ ] PO に設計書を見せ、未決事項を質問する。

**止まる: PO の承認があるまで実装しない。**

承認されたら:
- [ ] Status を `Approved`、PO 承認日を記入し、決定事項ログに「承認」を追記する。機能一覧の Status も更新する。

## 2. 実装
- [ ] 設計書どおりに実装する（Java は `.claude/rules/java-coding.md`、CSS は `doc/architecture.md`「CSS の方針」に従う）。
- [ ] 受け入れ条件ごとにテストを書く。テスト名に AC の ID を入れる（例: `ac03_*`）。
- [ ] ライブラリを足したら、`src/main/resources/third-party-licenses.csv` にも足す（ライセンスのページに出る。漏れるとテストが失敗する）。
- [ ] `./gradlew spotlessApply build` が通ることを確認する（Java 21 の `JAVA_HOME` を付ける。CLAUDE.md「環境の注意点」）。
- [ ] 見た目を確認するためにアプリを起動したら、確認後に CLAUDE.md の手順で必ず停止する。

**止まる: 設計書と違う判断が必要になったら、先に spec.md を更新して PO に確認する。**

## 3. 報告
- [ ] `doc/features/<feature>/acceptance.md` に、受け入れ条件ごとの確認方法と結果を書く（`✅ 自動` / `✅ 開発確認` / `⏳ PO 確認待ち`）。
- [ ] 400px の表示など、開発側で確認できないものは `⏳ PO 確認待ち` にして、PO に何を確認してほしいかを伝える。PO は、push して本番に反映された画面で確かめることもできる（下の「コミット・push」）。
- [ ] 機能一覧の Status を「実装済み・受け入れ待ち」にする。
- [ ] PO に受け入れ条件ごとの結果を報告する。

**止まる: PO の受け入れ判定を待つ。NG なら 2. 実装に戻る。**

## 4. 受け入れ（Done）
- [ ] spec.md の Status を `Done` にし、決定事項ログに「受け入れ OK」を追記する。
- [ ] acceptance.md に、PO の受け入れを記録する。
- [ ] `doc/README.md` の機能一覧を、状態 `DONE`・Status `Done` にする。
- [ ] `doc/backlog.md` に、この機能に関係する項目が残っていないか見直し、扱いを PO に確認する。
- [ ] 終わったことと、変えたファイルを PO に報告する。

## コミット・push（PO の指示があったときだけ）
どの段階でも、PO に言われたときだけする。
- [ ] `.claude/rules/commit.md` に従う。目的の違う変更はコミットを分け、メッセージに「なぜ」を書く。
- [ ] master に push すると、本番（Cloud Run）に自動でデプロイされる（`doc/deployment.md`）。push したら、GitHub Actions の deploy が成功したことを確かめて、PO に伝える。
- [ ] 見た目を変えたときは、PO に本番の画面（とくに幅 400px）を見てもらう。

## どの段階でも
- 会話の中で PO が決めたことは、その場で spec.md の本文と決定事項ログに反映する。
