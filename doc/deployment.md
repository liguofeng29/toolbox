# デプロイ（Google Cloud Run）

## 結論
- **Google Cloud Run（東京リージョン）にデプロイする。** 使っていないときはインスタンスが 0 台になり、料金がかからない。個人で使う程度のアクセスなら、**毎月の無料枠に収まり、ほぼ 0 円**で動く。
- master に push すると、GitHub Actions がテスト → コンテナの作成 → Cloud Run への反映までを自動で行う。
- GitHub Actions から Google Cloud へは **Workload Identity 連携**で入る。**鍵ファイル（サービスアカウントキー）を作らないので、漏れて困る認証情報がどこにも存在しない。** GitHub に置くのは、プロジェクト ID などの「秘密ではない識別子」だけ（リポジトリ変数）。

## 1. 料金の比較（2026-12 時点）
| サービス | アクセスがないときの料金 | 月額の目安（このアプリ・個人利用） | アプリの変更 |
|----------|--------------------------|------------------------------------|--------------|
| **Google Cloud Run** | **0 円**（インスタンスが 0 台になる） | **0 円**（無料枠に収まる） | なし（コンテナにするだけ） |
| AWS App Runner | かかる（最低 1 台分のメモリ料金） | 約 500 円〜（東京: メモリ 1 GB で $0.009 × 730 時間 ≒ $6.6） | なし |
| AWS Lambda | 0 円 | 0 円（無料枠に収まる） | **必要**（Spring Boot を Lambda 用に作り替え、起動の遅さへの対策も要る） |
| AWS ECS Fargate | かかる（タスク＋ロードバランサー） | 約 3,000 円〜（ロードバランサーだけで月 $16 以上） | なし |

→ 料金とアプリの変更の少なさの両方で、Cloud Run がいちばん有利。AWS で 0 円にできるのは Lambda だけで、作り替えが必要になる。

### Cloud Run の無料枠（毎月・請求先アカウントごと）
| 項目 | 無料枠 | このアプリでの使い方 |
|------|--------|----------------------|
| CPU | 180,000 vCPU 秒 | 1 回の表示は 0.1〜1 秒ほど（PDF の作成でも 1〜3 秒） |
| メモリ | 360,000 GiB 秒 | 1 GiB × 処理時間。上と同じく、リクエストを処理している間だけ数える |
| リクエスト | 200 万回 | |
| コンテナの保存（Artifact Registry） | 0.5 GB | 最新の 2 つだけを残す（1 つ約 150 MB） |

- 東京（`asia-northeast1`）は料金の Tier 1 で、無料枠の対象。
- 無料枠を超えたときの料金（Tier 1）: CPU $0.000024 / vCPU 秒、メモリ $0.0000025 / GiB 秒、リクエスト $0.40 / 100 万回。

### 料金が増える場合と、その備え
| 場合 | 備え |
|------|------|
| 大量のアクセス（攻撃を含む） | **インスタンスは最大 1 台**に制限する。1 台が 1 か月休まず動き続けても、約 $70（1 万円ほど）が上限 |
| 想定外の請求に気づかない | **予算アラート**を設定する（500 円の 50%・90%・100% でメール）。アラートは通知だけで、自動では止まらない |
| 保存したコンテナが増える | 最新の 2 つだけを残す（Artifact Registry のクリーンアップポリシー） |

## 2. 構成
```mermaid
flowchart LR
  Dev[master に push] --> GA[GitHub Actions<br>deploy.yml]
  GA -->|1. ./gradlew build| GA
  GA -->|2. Workload Identity 連携で入る<br>（鍵ファイルなし）| GCP[Google Cloud]
  GA -->|3. コンテナを保存| AR[Artifact Registry<br>asia-northeast1]
  GA -->|4. 反映| CR[Cloud Run<br>toolbox]
  AR --> CR
  User[利用者] -->|https://toolbox-….run.app| CR
```

### Cloud Run の設定
| 項目 | 値 | 理由 |
|------|----|------|
| リージョン | `asia-northeast1`（東京） | 利用者が日本。無料枠の対象（Tier 1） |
| 最小インスタンス数 | 0 | アクセスがないときは料金 0。代わりに、しばらく使われなかった後の最初の表示は 5〜10 秒ほど待つ |
| 最大インスタンス数 | 1 | 料金の上限を決めるため。1 台で 80 件まで同時に処理できるので、個人利用には足りる |
| メモリ | 1 GiB | 手元の確認で、PDF を続けて作ると最大約 410 MB を使った。512 MiB では余裕が小さい |
| CPU | 1、リクエストの処理中だけ割り当て（リクエスト単位の課金） | 処理していない間は課金されない |
| 起動時の CPU ブースト | 有効 | 最初の表示の待ち時間を短くする（追加料金なし） |
| 認証 | なし（誰でも開ける） | 公開の Web ツールのため |
| 実行するサービスアカウント | `toolbox-run`（権限なし） | アプリは Google Cloud の機能を使わないので、権限を持たせない |
| URL | Cloud Run が発行する `https://toolbox-….run.app` | 独自ドメインは使わない（必要になったら検討する） |

### コンテナ
- `Dockerfile` は、GitHub Actions でビルドした jar（`build/libs/toolbox.jar`）を、JRE だけのイメージ（`eclipse-temurin:21-jre`）に入れる。ビルドはコンテナの外で行い、Dockerfile は読みやすく短く保つ。
- root ではない利用者で実行する。

## 3. 初回の準備（PO が 1 回だけ行う）
Google アカウントでの操作が必要なので、PO が行う。ブラウザの Cloud Shell を使うので、パソコンに何かを入れる必要はない。

| # | 作業 | 場所 |
|---|------|------|
| 1 | Google Cloud のプロジェクトを作り、請求先アカウント（クレジットカード）を紐づける | [Google Cloud コンソール](https://console.cloud.google.com/) |
| 2 | 予算アラートを作る（金額 500 円、50%・90%・100% でメール） | コンソール →「お支払い」→「予算とアラート」 |
| 3 | Cloud Shell を開き、リポジトリを取得して準備のスクリプトを実行する（下記） | コンソール右上の「Cloud Shell をアクティブにする」 |
| 4 | スクリプトが最後に表示する 3 つの値を、GitHub のリポジトリ変数に登録する | GitHub →「Settings」→「Secrets and variables」→「Actions」→「Variables」 |
| 5 | GitHub Actions の deploy を手動で実行する（または master に push する） | GitHub →「Actions」→「deploy」→「Run workflow」 |

手順 3 で Cloud Shell に入力するコマンド（`<プロジェクト ID>` を置き換える）:
```bash
git clone https://github.com/liguofeng29/toolbox.git
cd toolbox
PROJECT_ID=<プロジェクト ID> GITHUB_REPO=liguofeng29/toolbox bash deploy/setup-gcp.sh
```

`deploy/setup-gcp.sh` が行うこと（何度実行しても同じ結果になる）:
1. 必要な API を有効にする（Cloud Run・Artifact Registry・IAM など）。
2. コンテナの置き場（Artifact Registry）を作り、最新の 2 つだけを残す設定にする。
3. サービスアカウントを 2 つ作る。デプロイ用の `github-deployer`（Cloud Run への反映とコンテナの保存だけができる）と、実行用の `toolbox-run`（権限なし）。
4. Workload Identity 連携を作る。**このリポジトリの master ブランチからの実行だけ**が `github-deployer` として入れるように制限する（フォークや別のブランチからは入れない）。
5. GitHub に登録する値を表示する。

### GitHub のリポジトリ変数（秘密ではない値だけ）
| 名前 | 中身 | 例 |
|------|------|----|
| `GCP_PROJECT_ID` | プロジェクト ID | `toolbox-123456` |
| `GCP_WORKLOAD_IDENTITY_PROVIDER` | Workload Identity 連携のプロバイダ名 | `projects/123/locations/global/workloadIdentityPools/github/providers/github-actions` |
| `GCP_DEPLOYER_SERVICE_ACCOUNT` | デプロイ用のサービスアカウント | `github-deployer@toolbox-123456.iam.gserviceaccount.com` |

- どれも、知られてもそれだけでは何もできない識別子。実際に入れるのは「このリポジトリの master で動く GitHub Actions」だけ（手順 4 の制限）。
- それでもリポジトリには書かず、変数として GitHub に持たせる（`.claude/rules/secrets.md`「環境ごとの設定」）。
- 変数が登録されるまでは、deploy の workflow は何もせずに終わる（push のたびに失敗しないように）。

## 4. 普段の流れ
1. master に push する。
2. GitHub Actions の `build`（既存）と `deploy` が動く。`deploy` はテストに合格したときだけ反映する。
3. 反映後の URL は、deploy の実行結果の最後に表示される。

## 決定事項ログ
| 日付 | 決定事項 | 決定者 |
|------|----------|--------|
| 2026-12-04 | Google Cloud Run にデプロイする。最も気にするのは料金 | PO |
| 2026-12-04 | 認証情報が必要なら、リポジトリの外（GitHub など）に持たせる | PO |
| 2026-12-04 | 鍵ファイルを使わず Workload Identity 連携にする（GitHub には秘密ではない識別子だけを変数で置く）。東京リージョン・最小 0・最大 1 台・メモリ 1 GiB・予算アラート 500 円 | 開発メンバー提案 |
