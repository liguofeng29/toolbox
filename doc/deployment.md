# デプロイ（Google Cloud Run）

## 結論
- **Google Cloud Run（東京リージョン）で動かす。** 個人で使う程度なら、毎月の無料枠に収まり、ほぼ 0 円。
- master に push すると、GitHub Actions が「テスト → コンテナを作る → Cloud Run に反映」まで自動でする。
- GitHub Actions は、**Workload Identity 連携**（鍵ファイルを使わずに Google Cloud に入る仕組み）で入る。鍵ファイルを作らないので、漏れて困る秘密がない。

## 1. 料金
- 使われていないときは、サーバー（インスタンス）が 0 台になり、料金がかからない。
- 無料枠（毎月）: CPU 180,000 vCPU 秒、メモリ 360,000 GiB 秒、リクエスト 200 万回、コンテナの保存 0.5 GB。

| 料金が増える場合 | 備え |
|------------------|------|
| 大量のアクセス（攻撃を含む） | インスタンスを**最大 1 台**にする。1 か月休まず動いても約 $70 が上限 |
| 想定外の請求に気づかない | **予算アラート**（500 円の 50%・90%・100% でメール）。通知だけで、自動では止まらない |
| 保存したコンテナが増える | 最新の 2 つだけを残す |

## 2. 構成
```mermaid
flowchart LR
  Dev[master に push] --> GA[GitHub Actions<br>deploy.yml]
  GA -->|1. ./gradlew build| GA
  GA -->|2. Workload Identity 連携で入る| GCP[Google Cloud]
  GA -->|3. コンテナを保存| AR[Artifact Registry]
  GA -->|4. 反映| CR[Cloud Run<br>toolbox]
  AR --> CR
  User[利用者] -->|https://toolbox-kdkk6qeq4q-an.a.run.app| CR
```

### Cloud Run の設定
| 項目 | 値 | 理由 |
|------|----|------|
| リージョン | `asia-northeast1`（東京） | 利用者が日本。無料枠の対象 |
| 最小インスタンス数 | 0 | アクセスがないときは 0 円。代わりに、しばらく使われなかった後の最初の表示は 5〜10 秒待つ |
| 最大インスタンス数 | 1 | 料金の上限を決めるため |
| メモリ | 1 GiB | PDF を続けて作ると約 410 MB を使うため |
| CPU | 1、リクエストの処理中だけ割り当て | 処理していない間は課金されない |
| 起動時の CPU ブースト | 有効 | 最初の表示の待ち時間を短くする（追加料金なし） |
| 誰が開けるか | 誰でも（ログイン不要） | 公開の Web ツールのため |
| アプリが動くときの身分 | `toolbox-run`（権限なし） | 指定しないと、権限の強い既定の身分で動いてしまうため |

### コンテナ
- `Dockerfile` は、GitHub Actions でビルドした jar を、JRE だけのイメージ（`eclipse-temurin:21-jre`）に入れる。
- root ではない利用者で実行する。

## 3. 初回の準備（PO が 1 回だけ行う）
| # | 作業 | 場所 |
|---|------|------|
| 1 | Google Cloud のプロジェクトを作り、請求先アカウントを紐づける | [Google Cloud コンソール](https://console.cloud.google.com/) |
| 2 | 予算アラートを作る（500 円、50%・90%・100% でメール） | コンソール →「お支払い」→「予算とアラート」 |
| 3 | Cloud Shell で、下のコマンドを実行する | コンソール右上の「Cloud Shell をアクティブにする」 |
| 4 | スクリプトが最後に表示する 3 つの値を、GitHub の**Variables**に登録する | GitHub →「Settings」→「Secrets and variables」→「Actions」→「Variables」 |
| 5 | deploy を手動で実行する（または master に push する） | GitHub →「Actions」→「deploy」→「Run workflow」 |

```bash
git clone https://github.com/liguofeng29/toolbox.git
cd toolbox
PROJECT_ID=<プロジェクト ID> GITHUB_REPO=liguofeng29/toolbox bash deploy/setup-gcp.sh
```

`deploy/setup-gcp.sh` がすること（何度実行しても同じ結果になる）:
1. 必要な API を有効にする。
2. コンテナの置き場（Artifact Registry）を作る。
3. サービスアカウントを 2 つ作る。デプロイ用の `github-deployer`（反映とコンテナの保存だけ）と、実行用の `toolbox-run`（権限なし）。
4. Workload Identity 連携を作る。**このリポジトリの master からだけ**入れるようにする。
5. GitHub に登録する値を表示する。

### GitHub のリポジトリ変数
| 名前 | 中身 |
|------|------|
| `GCP_PROJECT_ID` | プロジェクト ID |
| `GCP_WORKLOAD_IDENTITY_PROVIDER` | Workload Identity 連携のプロバイダ名 |
| `GCP_DEPLOYER_SERVICE_ACCOUNT` | デプロイ用のサービスアカウント |

- どれも秘密ではない値。それでもリポジトリには書かず、GitHub の変数に持たせる（`.claude/rules/secrets.md`）。
- Secrets ではなく **Variables** に、名前を正確に登録する。間違えると、deploy が権限エラーで失敗する。

## 4. 普段の流れ
1. master に push する。
2. GitHub Actions の `build` と `deploy` が動く。`deploy` はテストに合格したときだけ反映する。

## 5. 公開のしかた
- URL は Cloud Run が発行したもの（`https://toolbox-kdkk6qeq4q-an.a.run.app`）をそのまま使う。独自ドメインは使わない。
- HTTPS は自動（証明書は Google が発行・更新する）。
- **WAF は付けない。** ログイン・データベースがなく、利用者のデータも保存しないので、守る対象がほとんどないため。大量のアクセスによる料金は、最大 1 台と予算アラートで抑える。

## 6. セキュリティ
**コードは誰でも見られる。でも、デプロイできるのはリポジトリに書き込める人（今は PO だけ）だけ。**

他人がデプロイできない理由:
1. **GitHub**: deploy が動くのは、master への push と手動実行だけ。どちらも書き込み権限が要る。
2. **Google Cloud**: `liguofeng29/toolbox` の master 以外からは入れない（`deploy/setup-gcp.sh` の `--attribute-condition`）。フォークやプルリクエストからは入れない。

PO が守ること:
- **GitHub と Google のアカウントで 2 段階認証を有効にする。** 乗っ取られると、上の 2 つの関門が意味をなくすため。
- 他人のプルリクエストは、中身を確かめてから master にマージする。master に入ったコードは、そのまま本番に反映されるため。

## 決定事項ログ
| 日付 | 決定事項 | 決定者 |
|------|----------|--------|
| 2026-12-04 | Google Cloud Run にデプロイする。最も気にするのは料金（AWS で 0 円にできるのは Lambda だけで、アプリの作り替えが必要。App Runner は月 500 円〜、ECS Fargate は月 3,000 円〜） | PO |
| 2026-12-04 | 認証情報が必要なら、リポジトリの外（GitHub など）に持たせる | PO |
| 2026-12-04 | 鍵ファイルを使わず Workload Identity 連携にする（GitHub には秘密ではない識別子だけを変数で置く）。東京リージョン・最小 0・最大 1 台・メモリ 1 GiB・予算アラート 500 円 | 開発メンバー提案 |
| 2026-12-04 | 公開は Cloud Run の URL（`run.app`）のまま、WAF は付けない。独自ドメインが欲しくなったら Firebase Hosting などを後から足す（Cloud Armor はロードバランサーと合わせて月 3,000 円以上で高すぎる） | 開発メンバー提案（PO が記載を了承） |
| 2026-12-04 | 誰が何をできるか・PO が守ること（2 段階認証、プルリクエストの確認）を記録する（6 章） | PO |
| 2026-12-04 | 初回のデプロイに成功。公開 URL（`https://toolbox-kdkk6qeq4q-an.a.run.app`）を README に載せる（公開を前提とした URL で、秘密は含まない） | PO |
| 2026-12-04 | deployment.md は結論と必要な手順だけにし、簡潔にする。比べた案や細かい補足は書かない | PO |
