# デプロイ（Google Cloud Run）

## 結論
- **Google Cloud Run（東京リージョン）で動かす。**
  - 使われていないときは、動いているサーバー（インスタンス）が 0 台になる。そのあいだは料金がかからない。
  - 個人で使う程度なら、**毎月の無料枠に収まり、ほぼ 0 円**で動く。
- master に push すると、GitHub Actions が自動で「テスト → コンテナを作る → Cloud Run に反映」までする。
- GitHub Actions は、**Workload Identity 連携**（鍵ファイルを使わずに Google Cloud に入る仕組み）で Google Cloud に入る。
  - **鍵ファイル（サービスアカウントキー）を作らない。そのため、漏れて困る秘密がどこにもない。**
  - GitHub に置くのは、プロジェクト ID などの秘密ではない値だけ（リポジトリ変数）。

## 1. 料金の比較（2026-12 時点）
| サービス | アクセスがないときの料金 | 月額の目安（このアプリ・個人利用） | アプリの変更 |
|----------|--------------------------|------------------------------------|--------------|
| **Google Cloud Run** | **0 円**（インスタンスが 0 台になる） | **0 円**（無料枠に収まる） | なし（コンテナにするだけ） |
| AWS App Runner | かかる（最低 1 台分のメモリ料金） | 約 500 円〜（東京: メモリ 1 GB で $0.009 × 730 時間 ≒ $6.6） | なし |
| AWS Lambda | 0 円 | 0 円（無料枠に収まる） | **必要**（Spring Boot を Lambda 用に作り替え、起動の遅さへの対策も要る） |
| AWS ECS Fargate | かかる（タスク＋ロードバランサー） | 約 3,000 円〜（ロードバランサーだけで月 $16 以上） | なし |

→ 料金でも、アプリを変えずに済む点でも、Cloud Run がいちばんよい。AWS で 0 円にできるのは Lambda だけで、アプリの作り替えが必要になる。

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
  User[利用者] -->|https://toolbox-kdkk6qeq4q-an.a.run.app| CR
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
| 実行するサービスアカウント（アプリが Google Cloud の中で使う身分） | `toolbox-run`（権限なし） | アプリは Google Cloud の機能を使わないので、権限を持たせない |
| URL | Cloud Run が発行した `https://toolbox-kdkk6qeq4q-an.a.run.app` | 独自ドメインは使わない（必要になったら検討する） |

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
- すでに clone してあるときは、`cd ~/toolbox && git pull` で最新にしてから、3 行目だけを実行する。
- プロジェクト ID は `gcloud projects list` の `PROJECT_ID` の列で確かめられる。

`deploy/setup-gcp.sh` がすること（何度実行しても、同じ結果になる）:
1. 必要な API を有効にする（Cloud Run・Artifact Registry・IAM など）。
2. コンテナの置き場（Artifact Registry）を作り、最新の 2 つだけを残す設定にする。
3. サービスアカウント（Google Cloud の中で使う身分）を 2 つ作る。
   - デプロイ用の `github-deployer`: Cloud Run への反映と、コンテナの保存だけができる。
   - 実行用の `toolbox-run`: 権限なし。
4. Workload Identity 連携を作る。**このリポジトリの master ブランチから動かしたときだけ**、`github-deployer` として入れるようにする。フォークや別のブランチからは入れない。
5. GitHub に登録する値を表示する。

### GitHub のリポジトリ変数（秘密ではない値だけ）
| 名前 | 中身 | 例 |
|------|------|----|
| `GCP_PROJECT_ID` | プロジェクト ID | `toolbox-123456` |
| `GCP_WORKLOAD_IDENTITY_PROVIDER` | Workload Identity 連携のプロバイダ名 | `projects/123/locations/global/workloadIdentityPools/github/providers/github-actions` |
| `GCP_DEPLOYER_SERVICE_ACCOUNT` | デプロイ用のサービスアカウント | `github-deployer@toolbox-123456.iam.gserviceaccount.com` |

- どれも、知られただけでは何もできない値。実際に入れるのは「このリポジトリの master で動く GitHub Actions」だけ（手順 4 の制限）。
- それでもリポジトリには書かず、変数として GitHub に持たせる（`.claude/rules/secrets.md`「環境ごとの設定」）。
- **Variables タブに、名前を正確に登録する。** Secrets タブに入れたり、名前を打ち間違えたりすると、workflow に値が届かない。
  - `GCP_DEPLOYER_SERVICE_ACCOUNT` が届かないと、`github-deployer` ではない身分でログインしてしまう。そして、コンテナの保存で「権限がない」（`artifactregistry.repositories.uploadArtifacts` denied）と失敗する。初回のデプロイで、この失敗が起きた。
- 変数が登録されるまでは、deploy の workflow は何もせずに終わる（push のたびに失敗しないように）。

## 4. 普段の流れ
1. master に push する。
2. GitHub Actions の `build`（既存）と `deploy` が動く。`deploy` はテストに合格したときだけ反映する。
3. 反映後の URL は、deploy の実行結果の最後に表示される。

## 5. 公開のしかた（ドメイン・HTTPS・WAF）
**今は Cloud Run が発行する URL をそのまま使い、WAF は付けない（0 円）。** 独自ドメインが欲しくなったら、後から足す。

| 項目 | 今の状態 |
|------|----------|
| URL | `https://toolbox-kdkk6qeq4q-an.a.run.app`（Cloud Run が発行。名前は変えられない。README にも載せている） |
| HTTPS | 自動。証明書は Google が発行・更新する（作業・費用なし） |
| 独自ドメイン | 使わない |
| WAF | なし（Cloud Run 単体には WAF がない） |
| DDoS | Google の入口（フロントエンド）で、大規模な攻撃はある程度防がれる |

### WAF を付けない理由
- ログイン・データベースがなく、利用者のデータも保存しない。WAF で守る対象がほとんどない。
- 入力には上限がある（100,000 文字、ファイルは 1 MB）。Markdown の HTML タグは文字のまま出し、PDF の作成時に外部の URL を読まない。
- いちばんのリスクは、大量のアクセスで料金が増えること。これは、最大 1 台の制限と予算アラートで抑える（1 章）。本格的な WAF（Cloud Armor）は、ロードバランサーと合わせて**毎月 3,000 円以上**かかり、守る対象に比べて高すぎる。

### 後から足せる方法
| 方法 | 独自ドメイン | WAF | 費用 |
|------|--------------|-----|------|
| A. 今のまま | なし | なし | 0 円 |
| B. Firebase Hosting を前に置く | あり（HTTPS も自動・無料） | なし | ドメイン代だけ（年 1,500〜2,000 円ほど） |
| C. B に Cloudflare（無料プラン）を足す | あり | 簡易的なもの | ドメイン代だけ（※設定の細部は、選ぶときに確かめる） |
| D. ロードバランサー＋Cloud Armor | あり | 本格的 | 月 3,000 円以上（ロードバランサー約 $18、Cloud Armor $5＋ルール 1 つにつき $1） |

- Cloud Run のドメインマッピング（独自ドメインを直接つなぐ機能）は、プレビュー版で Google が本番に勧めていないので使わない。

## 6. セキュリティ（誰が何をできるか）
**コードと仕組みは、誰でも見られる。でも、この環境にデプロイしたり変更したりできるのは、リポジトリに書き込める人（今は PO だけ）だけ。**

| やりたいこと | 他人 | PO |
|--------------|------|----|
| コード・deploy.yml・スクリプトを見る | できる（公開リポジトリ） | できる |
| 公開したツール（`run.app` の URL）を使う | できる（公開する目的どおり） | できる |
| この環境にデプロイする | **できない** | できる |
| Google Cloud の設定を見る・変える | **できない** | できる |
| コードをコピーして、自分の Google Cloud にデプロイする | できる（この環境には影響しない） | — |

### 他人がデプロイできない理由（関門が 2 つある）
1. **GitHub**: deploy が動くのは「master への push」と「手動実行」だけ。どちらもリポジトリへの書き込み権限が要る。
2. **Google Cloud**: GitHub Actions が出す証明書には、どのリポジトリ・どのブランチで動いているかが書いてある。証明書には GitHub が署名しているので、偽物は作れない。
   - Google Cloud は、`liguofeng29/toolbox` の master 以外を断る（`deploy/setup-gcp.sh` の `--attribute-condition`）。
   - そのため、フォークで deploy.yml を書き換えて動かしても、プルリクエストから動かしても入れない。

さらに、鍵ファイルがどこにも存在しないので、盗まれるものもない。

### 知っておくこと
- 公開リポジトリでは、GitHub Actions の実行ログを誰でも見られる。ログには、プロジェクト ID やサービスアカウントの名前が出る。ただし、これらは宛先を示す名前で、それだけでは何もできない（上の関門 2 で止まる）。
- 公開の URL は誰でも開けるので、大量のアクセスを受ける可能性はある。料金は最大 1 台の制限と予算アラートで抑える（1 章）。

### PO が守ること
| こと | 理由 |
|------|------|
| **GitHub と Google のアカウントで 2 段階認証を有効にする** | 残るリスクのうち最大のものは、アカウントの乗っ取り。乗っ取られると、上の関門はどちらも意味がなくなる |
| 他人のプルリクエストは、中身を確認してから master にマージする | master に入ったコードは、そのまま本番に反映される |

## 決定事項ログ
| 日付 | 決定事項 | 決定者 |
|------|----------|--------|
| 2026-12-04 | Google Cloud Run にデプロイする。最も気にするのは料金 | PO |
| 2026-12-04 | 認証情報が必要なら、リポジトリの外（GitHub など）に持たせる | PO |
| 2026-12-04 | 鍵ファイルを使わず Workload Identity 連携にする（GitHub には秘密ではない識別子だけを変数で置く）。東京リージョン・最小 0・最大 1 台・メモリ 1 GiB・予算アラート 500 円 | 開発メンバー提案 |
| 2026-12-04 | 公開は Cloud Run の URL（`run.app`）のまま、WAF は付けない。独自ドメインが欲しくなったら Firebase Hosting などを後から足す（5 章） | 開発メンバー提案（PO が記載を了承） |
| 2026-12-04 | 誰が何をできるか・PO が守ること（2 段階認証、プルリクエストの確認）を記録する（6 章） | PO |
| 2026-12-04 | 初回のデプロイに成功。公開 URL（`https://toolbox-kdkk6qeq4q-an.a.run.app`）を README に載せる（公開を前提とした URL で、秘密は含まない） | PO |
