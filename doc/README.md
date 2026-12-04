# 開発ドキュメント

開発の進め方と、機能の状態をまとめた文書。PO と開発メンバーが読む。

## 機能一覧と状態
全機能の状態はこの表で管理する（状態ごとにフォルダは分けない。移動のたびに参照が壊れるため）。

| 状態 | 意味 | どこにあるか |
|------|------|--------------|
| TODO | 要望・アイデア。まだ設計書がない（新規・エンハンス・バグ） | [backlog.md](backlog.md) |
| WIP | 設計中（Draft）または実装中・受け入れ待ち（Approved） | `features/<feature>/` |
| DONE | PO が受け入れた（Done） | `features/<feature>/` |

| 機能 | 状態 | Status | 仕様 | 受け入れ確認結果 |
|------|------|--------|------|------------------|
| ポータル（ホーム・共通レイアウト） | WIP | Approved v1.5（実装済み・受け入れ待ち） | [spec.md](features/portal/spec.md) | [acceptance.md](features/portal/acceptance.md) |
| 年間カレンダー | DONE | Done（v2.12） | [spec.md](features/year-calendar/spec.md) | [acceptance.md](features/year-calendar/acceptance.md) |
| JSON 整形 | DONE | Done（v2） | [spec.md](features/json-formatter/spec.md) | [acceptance.md](features/json-formatter/acceptance.md) |
| QR コード生成 | DONE | Done | [spec.md](features/qr-code/spec.md) | [acceptance.md](features/qr-code/acceptance.md) |
| YAML ⇔ JSON 変換 | DONE | Done | [spec.md](features/yaml-json/spec.md) | [acceptance.md](features/yaml-json/acceptance.md) |
| 正規表現テスター | DONE | Done | [spec.md](features/regex-tester/spec.md) | [acceptance.md](features/regex-tester/acceptance.md) |
| タイマー | DONE | Done（v2） | [spec.md](features/timer/spec.md) | [acceptance.md](features/timer/acceptance.md) |
| Markdown の変換 | DONE | Done | [spec.md](features/markdown-export/spec.md) | [acceptance.md](features/markdown-export/acceptance.md) |

## 開発フロー（設計書駆動）
```mermaid
flowchart LR
  A[PO: 要望] --> T[backlog.md に記録]
  T --> B[開発: 設計書 Draft]
  B --> C{PO レビュー}
  C -- 修正 --> B
  C -- 承認 --> D[開発: 実装・テスト]
  D --> E[開発: 受け入れ条件ごとに報告]
  E --> F{PO 受け入れ}
  F -- NG --> D
  F -- OK --> G[Done]
```

1. **要望**: PO が、作りたいものと目的を伝える。
   - すぐに取りかからないものは、`backlog.md` に書いておく。カテゴリ・機能・種類（新規 / エンハンス / バグ）を付ける。
   - 取りかかるときは、新規なら `/add-feature`、エンハンス・バグなら `/fix-feature` を使う。
2. **設計書（Draft）**: 開発メンバーが `features/_template/` を `features/<feature>/` にコピーし、`spec.md` を書く。
   - 受け入れ条件は、確かめられる形（Given / When / Then）で書く。
   - 取りかかった要望は、`backlog.md` から消す。
3. **レビュー → 承認**: PO が承認したら Status を `Approved` にする。
4. **実装**: 設計書どおりに実装する。設計を変える必要が出たら、先に設計書を更新して PO に確認する。
5. **報告**: 受け入れ条件ごとに、確かめ方（自動テストか、人が確かめたか）と結果を `acceptance.md` に書いて、PO に伝える。
6. **受け入れ**: PO が OK を出したら Status を `Done` にし、上の機能一覧の状態を DONE にする。

コミット・push は、どの段階でも PO の指示があるときだけする。master に push すると、本番に自動で反映される（[deployment.md](deployment.md)）。PO は、400px の表示などを本番の画面で確かめられる。

## 体制
| 役割 | 担当 | 責任 |
|------|------|------|
| プロダクトオーナー（PO） | ユーザー | 要求の提示、優先順位付け、設計書の承認、受け入れ判定 |
| 開発メンバー | Claude | 設計書の作成、実装、テスト、受け入れ条件ごとの結果報告 |

## フォルダ構成
```
doc/
├── README.md            このファイル（開発フロー・機能一覧）
├── architecture.md      全体設計・非機能要件
├── backlog.md           TODO: まだ設計していない要望・アイデア、定期作業
├── deployment.md        デプロイ（Google Cloud Run）
└── features/
    ├── _template/       新しい機能のひな形（フォルダごとコピーして使う）
    └── <feature>/       機能ごとのフォルダ
        ├── spec.md          仕様・受け入れ条件・決定事項ログ
        ├── acceptance.md    受け入れ確認結果
        └── images/          確認時のスクリーンショットなど（必要になったら作る）
```

## その他のドキュメント
- [architecture.md](architecture.md) — 全体設計（技術スタック・パッケージ構成・非機能要件・CSS とログの方針）
- [deployment.md](deployment.md) — デプロイ（Google Cloud Run。料金・構成・初回の準備・公開のしかた・セキュリティ）
