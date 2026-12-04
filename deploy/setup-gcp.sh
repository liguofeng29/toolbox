#!/usr/bin/env bash
# Google Cloud 側の初回の準備（doc/deployment.md「3. 初回の準備」）。
#
# 使い方（Cloud Shell で実行する）:
#   PROJECT_ID=<プロジェクト ID> GITHUB_REPO=<owner/repo> bash deploy/setup-gcp.sh
#
# 何度実行しても同じ結果になる（作成済みのものは作り直さない）。
# 鍵ファイル（サービスアカウントキー）は作らない。GitHub Actions は Workload Identity 連携で入る。
set -euo pipefail

: "${PROJECT_ID:?PROJECT_ID を指定してください}"
: "${GITHUB_REPO:?GITHUB_REPO を指定してください（例: owner/toolbox）}"

# deploy.yml と同じ値にする
REGION=asia-northeast1
REPOSITORY=toolbox
DEPLOYER=github-deployer
RUNTIME=toolbox-run
POOL=github
PROVIDER=github-actions

DEPLOYER_EMAIL="${DEPLOYER}@${PROJECT_ID}.iam.gserviceaccount.com"
RUNTIME_EMAIL="${RUNTIME}@${PROJECT_ID}.iam.gserviceaccount.com"

gcloud config set project "$PROJECT_ID"
PROJECT_NUMBER=$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')

echo "== 1. API を有効にする"
gcloud services enable \
  run.googleapis.com \
  artifactregistry.googleapis.com \
  iam.googleapis.com \
  iamcredentials.googleapis.com \
  sts.googleapis.com

echo "== 2. コンテナの置き場（Artifact Registry）を作る"
if ! gcloud artifacts repositories describe "$REPOSITORY" --location="$REGION" >/dev/null 2>&1; then
  gcloud artifacts repositories create "$REPOSITORY" \
    --repository-format=docker --location="$REGION" \
    --description="toolbox のコンテナ"
fi
# 無料枠（0.5 GB）に収まるよう、最新の 2 つだけを残す
CLEANUP_POLICY=$(mktemp)
cat > "$CLEANUP_POLICY" <<'JSON'
[
  {"name": "keep-latest-2", "action": {"type": "Keep"}, "mostRecentVersions": {"keepCount": 2}},
  {"name": "delete-others", "action": {"type": "Delete"}, "condition": {"tagState": "any"}}
]
JSON
gcloud artifacts repositories set-cleanup-policies "$REPOSITORY" \
  --location="$REGION" --policy="$CLEANUP_POLICY" --no-dry-run
rm -f "$CLEANUP_POLICY"

echo "== 3. サービスアカウントを作る"
create_service_account() {
  local name=$1 description=$2
  if ! gcloud iam service-accounts describe "${name}@${PROJECT_ID}.iam.gserviceaccount.com" >/dev/null 2>&1; then
    gcloud iam service-accounts create "$name" --display-name="$description"
  fi
}
create_service_account "$RUNTIME" "toolbox の実行用（権限なし）"
create_service_account "$DEPLOYER" "GitHub Actions からのデプロイ用"

# デプロイ用: Cloud Run への反映（誰でも開ける設定を含む）と、コンテナの保存だけ
gcloud projects add-iam-policy-binding "$PROJECT_ID" \
  --member="serviceAccount:${DEPLOYER_EMAIL}" --role=roles/run.admin --condition=None >/dev/null
gcloud artifacts repositories add-iam-policy-binding "$REPOSITORY" --location="$REGION" \
  --member="serviceAccount:${DEPLOYER_EMAIL}" --role=roles/artifactregistry.writer >/dev/null
# デプロイ用が、実行用のサービスアカウントを Cloud Run に割り当てられるようにする
gcloud iam service-accounts add-iam-policy-binding "$RUNTIME_EMAIL" \
  --member="serviceAccount:${DEPLOYER_EMAIL}" --role=roles/iam.serviceAccountUser >/dev/null

echo "== 4. Workload Identity 連携を作る（このリポジトリの master からだけ入れる）"
if ! gcloud iam workload-identity-pools describe "$POOL" --location=global >/dev/null 2>&1; then
  gcloud iam workload-identity-pools create "$POOL" --location=global --display-name="GitHub"
fi
if ! gcloud iam workload-identity-pools providers describe "$PROVIDER" \
  --location=global --workload-identity-pool="$POOL" >/dev/null 2>&1; then
  gcloud iam workload-identity-pools providers create-oidc "$PROVIDER" \
    --location=global --workload-identity-pool="$POOL" \
    --display-name="GitHub Actions" \
    --issuer-uri="https://token.actions.githubusercontent.com" \
    --attribute-mapping="google.subject=assertion.sub,attribute.repository=assertion.repository,attribute.ref=assertion.ref" \
    --attribute-condition="assertion.repository == '${GITHUB_REPO}' && assertion.ref == 'refs/heads/master'"
fi
gcloud iam service-accounts add-iam-policy-binding "$DEPLOYER_EMAIL" \
  --role=roles/iam.workloadIdentityUser \
  --member="principalSet://iam.googleapis.com/projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/${POOL}/attribute.repository/${GITHUB_REPO}" >/dev/null

echo
echo "== 5. 次の 3 つを GitHub のリポジトリ変数に登録してください"
echo "   （Settings → Secrets and variables → Actions → Variables → New repository variable）"
echo
echo "GCP_PROJECT_ID=${PROJECT_ID}"
echo "GCP_WORKLOAD_IDENTITY_PROVIDER=projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/${POOL}/providers/${PROVIDER}"
echo "GCP_DEPLOYER_SERVICE_ACCOUNT=${DEPLOYER_EMAIL}"
